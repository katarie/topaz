package com.dualframe.pro.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dualframe.pro.domain.model.Recording

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "file_name") val fileName: String,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    @ColumnInfo(name = "file_size_bytes") val fileSizeBytes: Long,
    val resolution: String,
    val fps: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "thumbnail_path") val thumbnailPath: String? = null,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
)

fun RecordingEntity.toDomain() = Recording(
    id = id,
    filePath = filePath,
    fileName = fileName,
    durationMs = durationMs,
    fileSizeBytes = fileSizeBytes,
    resolution = resolution,
    fps = fps,
    createdAt = createdAt,
    thumbnailPath = thumbnailPath,
    isFavorite = isFavorite,
)

fun Recording.toEntity() = RecordingEntity(
    id = id,
    filePath = filePath,
    fileName = fileName,
    durationMs = durationMs,
    fileSizeBytes = fileSizeBytes,
    resolution = resolution,
    fps = fps,
    createdAt = createdAt,
    thumbnailPath = thumbnailPath,
    isFavorite = isFavorite,
)
