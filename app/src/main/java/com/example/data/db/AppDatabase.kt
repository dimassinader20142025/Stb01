package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import com.example.data.model.RecordingEntity
import com.example.data.model.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PortalDao {
    @Query("SELECT * FROM portals ORDER BY createdAt DESC")
    fun getAllPortals(): Flow<List<PortalEntity>>

    @Query("SELECT * FROM portals WHERE isActive = 1 LIMIT 1")
    fun getActivePortal(): Flow<PortalEntity?>

    @Query("SELECT * FROM portals WHERE isActive = 1 LIMIT 1")
    suspend fun getActivePortalSync(): PortalEntity?

    @Query("SELECT * FROM portals")
    suspend fun getAllPortalsSync(): List<PortalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortal(portal: PortalEntity): Long

    @Update
    suspend fun updatePortal(portal: PortalEntity)

    @Query("UPDATE portals SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE portals SET isActive = 1 WHERE id = :portalId")
    suspend fun setActivePortal(portalId: Long)

    @Query("DELETE FROM portals WHERE id = :portalId")
    suspend fun deletePortal(portalId: Long)
}

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels WHERE portalId = :portalId ORDER BY channelNumber ASC")
    fun getChannelsForPortal(portalId: Long): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE portalId = :portalId ORDER BY channelNumber ASC")
    suspend fun getChannelsForPortalSync(portalId: Long): List<ChannelEntity>

    @Query("SELECT * FROM channels WHERE isFavorite = 1")
    fun getFavoriteChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT DISTINCT category FROM channels WHERE portalId = :portalId")
    fun getCategoriesForPortal(portalId: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Query("DELETE FROM channels WHERE portalId = :portalId")
    suspend fun deleteChannelsForPortal(portalId: Long)

    @Query("UPDATE channels SET isFavorite = :isFavorite WHERE id = :channelId")
    suspend fun updateFavoriteStatus(channelId: Long, isFavorite: Boolean)

    @Query("SELECT * FROM channels WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchChannels(query: String): Flow<List<ChannelEntity>>
}

@Dao
interface EpgDao {
    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId AND endTime >= :currentTime ORDER BY startTime ASC")
    fun getUpcomingPrograms(channelId: Long, currentTime: Long): Flow<List<EpgProgramEntity>>

    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId AND startTime <= :currentTime AND endTime >= :currentTime LIMIT 1")
    suspend fun getCurrentProgram(channelId: Long, currentTime: Long): EpgProgramEntity?

    @Query("SELECT * FROM epg_programs WHERE startTime >= :startTime AND endTime <= :endTime ORDER BY startTime ASC")
    fun getEpgForTimeRange(startTime: Long, endTime: Long): Flow<List<EpgProgramEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpgPrograms(programs: List<EpgProgramEntity>)

    @Query("DELETE FROM epg_programs WHERE channelId = :channelId")
    suspend fun deleteEpgForChannel(channelId: Long)
}

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings ORDER BY startTime DESC")
    fun getAllRecordings(): Flow<List<RecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(recording: RecordingEntity): Long

    @Query("DELETE FROM recordings WHERE id = :recordingId")
    suspend fun deleteRecording(recordingId: Long)
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY lastWatchedTime DESC LIMIT 20")
    fun getRecentHistory(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: WatchHistoryEntity)
}

@Database(
    entities = [
        PortalEntity::class,
        ChannelEntity::class,
        EpgProgramEntity::class,
        RecordingEntity::class,
        WatchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun portalDao(): PortalDao
    abstract fun channelDao(): ChannelDao
    abstract fun epgDao(): EpgDao
    abstract fun recordingDao(): RecordingDao
    abstract fun watchHistoryDao(): WatchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stb_emulator_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
