package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PortalType {
    STALKER,
    M3U
}

@Entity(tableName = "portals")
data class PortalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: PortalType,
    val url: String,
    val macAddress: String = "00:1A:79:00:00:01",
    val username: String? = null,
    val password: String? = null,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val portalId: Long,
    val channelNumber: Int,
    val name: String,
    val logoUrl: String? = null,
    val streamUrl: String,
    val category: String = "General",
    val isFavorite: Boolean = false,
    val cmd: String? = null, // Stalker cmd
    val epgId: String? = null
)

@Entity(tableName = "epg_programs")
data class EpgProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: Long,
    val channelName: String,
    val title: String,
    val description: String,
    val startTime: Long, // Epoch ms
    val endTime: Long,   // Epoch ms
    val category: String = "General",
    val posterUrl: String? = null
)

enum class RecordingStatus {
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    FAILED
}

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: Long,
    val channelName: String,
    val programTitle: String,
    val startTime: Long,
    val durationMs: Long,
    val filePath: String,
    val fileSizeBytes: Long = 0,
    val status: RecordingStatus = RecordingStatus.COMPLETED,
    val streamUrl: String
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelId: Long,
    val channelName: String,
    val streamUrl: String,
    val lastWatchedTime: Long = System.currentTimeMillis(),
    val durationWatchedMs: Long = 0
)
