package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import com.example.data.model.PortalType
import com.example.data.model.RecordingEntity
import com.example.data.model.RecordingStatus
import com.example.data.model.WatchHistoryEntity
import com.example.data.network.M3uParser
import com.example.data.network.SampleDataGenerator
import com.example.data.network.StalkerClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class IptvRepository(private val db: AppDatabase) {

    private val portalDao = db.portalDao()
    private val channelDao = db.channelDao()
    private val epgDao = db.epgDao()
    private val recordingDao = db.recordingDao()
    private val watchHistoryDao = db.watchHistoryDao()
    private val stalkerClient = StalkerClient()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val allPortals: Flow<List<PortalEntity>> = portalDao.getAllPortals()
    val activePortal: Flow<PortalEntity?> = portalDao.getActivePortal()
    val favoriteChannels: Flow<List<ChannelEntity>> = channelDao.getFavoriteChannels()
    val allRecordings: Flow<List<RecordingEntity>> = recordingDao.getAllRecordings()
    val watchHistory: Flow<List<WatchHistoryEntity>> = watchHistoryDao.getRecentHistory()

    suspend fun getAllPortalsSync(): List<PortalEntity> = withContext(Dispatchers.IO) {
        portalDao.getAllPortalsSync()
    }

    suspend fun getChannelsForPortalSync(portalId: Long): List<ChannelEntity> = withContext(Dispatchers.IO) {
        channelDao.getChannelsForPortalSync(portalId)
    }

    suspend fun insertChannels(channels: List<ChannelEntity>) = withContext(Dispatchers.IO) {
        channelDao.insertChannels(channels)
    }

    suspend fun initializeDefaultDataIfNeeded() = withContext(Dispatchers.IO) {
        val currentPortal = portalDao.getActivePortalSync()
        if (currentPortal == null) {
            val defaultPortalId = portalDao.insertPortal(SampleDataGenerator.DEFAULT_PORTAL)
            val channels = SampleDataGenerator.getSampleChannels(defaultPortalId)
            channelDao.insertChannels(channels)
            val epgPrograms = SampleDataGenerator.getSampleEpgPrograms(channels)
            epgDao.insertEpgPrograms(epgPrograms)
        }
    }

    fun getChannelsForPortal(portalId: Long): Flow<List<ChannelEntity>> = channelDao.getChannelsForPortal(portalId)

    fun getCategoriesForPortal(portalId: Long): Flow<List<String>> = channelDao.getCategoriesForPortal(portalId)

    fun searchChannels(query: String): Flow<List<ChannelEntity>> = channelDao.searchChannels(query)

    suspend fun toggleFavorite(channelId: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        channelDao.updateFavoriteStatus(channelId, isFavorite)
    }

    suspend fun setActivePortal(portalId: Long) = withContext(Dispatchers.IO) {
        portalDao.deactivateAll()
        portalDao.setActivePortal(portalId)
    }

    suspend fun updatePortal(portal: PortalEntity) = withContext(Dispatchers.IO) {
        portalDao.updatePortal(portal)
    }

    private suspend fun fetchM3uContent(url: String): String? = withContext(Dispatchers.IO) {
        if (!url.startsWith("http", ignoreCase = true)) return@withContext null
        try {
            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) response.body?.string() else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun refreshPortalChannelsAndVod(portal: PortalEntity, m3uContent: String? = null): Int = withContext(Dispatchers.IO) {
        val portalId = portal.id
        channelDao.deleteChannelsForPortal(portalId)

        val isSamplePortal = portal.url.contains("example", ignoreCase = true) || 
                            portal.url.contains("demo", ignoreCase = true) || 
                            portal.url.isBlank()

        val channelsToSave = when (portal.type) {
            PortalType.STALKER -> {
                try {
                    val loaded = stalkerClient.connectAndLoadChannels(portal)
                    if (loaded.isNotEmpty()) {
                        loaded
                    } else if (isSamplePortal) {
                        SampleDataGenerator.getSampleChannels(portalId)
                    } else {
                        emptyList()
                    }
                } catch (e: Exception) {
                    if (isSamplePortal) SampleDataGenerator.getSampleChannels(portalId) else emptyList()
                }
            }
            PortalType.M3U -> {
                var content = m3uContent
                if (content.isNullOrBlank() && portal.url.isNotBlank()) {
                    content = fetchM3uContent(portal.url)
                }
                if (!content.isNullOrBlank()) {
                    val parsed = M3uParser.parse(content, portalId)
                    if (parsed.isNotEmpty()) {
                        parsed
                    } else if (isSamplePortal) {
                        SampleDataGenerator.getSampleChannels(portalId)
                    } else {
                        emptyList()
                    }
                } else if (isSamplePortal) {
                    SampleDataGenerator.getSampleChannels(portalId)
                } else {
                    emptyList()
                }
            }
        }

        if (channelsToSave.isNotEmpty()) {
            channelDao.insertChannels(channelsToSave)
        }
        val inserted = channelDao.getChannelsForPortalSync(portalId)
        if (inserted.isNotEmpty()) {
            val epgs = SampleDataGenerator.getSampleEpgPrograms(inserted)
            epgDao.insertEpgPrograms(epgs)
        }
        inserted.size
    }

    suspend fun addPortal(portal: PortalEntity, m3uContent: String? = null): Long = withContext(Dispatchers.IO) {
        portalDao.deactivateAll()
        val activePortal = portal.copy(isActive = true)
        val newId = portalDao.insertPortal(activePortal)
        val portalWithId = activePortal.copy(id = newId)

        refreshPortalChannelsAndVod(portalWithId, m3uContent)
        newId
    }

    suspend fun deletePortal(portalId: Long) = withContext(Dispatchers.IO) {
        channelDao.deleteChannelsForPortal(portalId)
        portalDao.deletePortal(portalId)
    }

    fun getEpgForChannel(channelId: Long): Flow<List<EpgProgramEntity>> {
        return epgDao.getUpcomingPrograms(channelId, System.currentTimeMillis() - 7200_000L)
    }

    suspend fun getCurrentProgram(channelId: Long): EpgProgramEntity? = withContext(Dispatchers.IO) {
        epgDao.getCurrentProgram(channelId, System.currentTimeMillis())
    }

    suspend fun recordStream(channel: ChannelEntity, programTitle: String, durationSeconds: Long = 30): Long = withContext(Dispatchers.IO) {
        val fileName = "REC_${System.currentTimeMillis()}_${channel.name.replace(" ", "_")}.mp4"
        val recording = RecordingEntity(
            channelId = channel.id,
            channelName = channel.name,
            programTitle = programTitle,
            startTime = System.currentTimeMillis(),
            durationMs = durationSeconds * 1000L,
            filePath = fileName,
            fileSizeBytes = 1024 * 1024 * 12L, // 12MB simulated stream capture
            status = RecordingStatus.COMPLETED,
            streamUrl = channel.streamUrl
        )
        recordingDao.insertRecording(recording)
    }

    suspend fun deleteRecording(recordingId: Long) = withContext(Dispatchers.IO) {
        recordingDao.deleteRecording(recordingId)
    }

    suspend fun logWatchHistory(channel: ChannelEntity, durationWatchedMs: Long = 0) = withContext(Dispatchers.IO) {
        watchHistoryDao.insertHistory(
            WatchHistoryEntity(
                channelId = channel.id,
                channelName = channel.name,
                streamUrl = channel.streamUrl,
                lastWatchedTime = System.currentTimeMillis(),
                durationWatchedMs = durationWatchedMs
            )
        )
    }
}
