package com.dualframe.pro.domain.model

data class Recording(
    val id: Long = 0,
    val filePath: String,
    val fileName: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val resolution: String,
    val fps: Int,
    val createdAt: Long,
    val thumbnailPath: String? = null,
    val isFavorite: Boolean = false,
)

fun Recording.formattedDuration(): String {
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

fun Recording.formattedSize(): String {
    return when {
        fileSizeBytes > 1_073_741_824 -> "%.1f GB".format(fileSizeBytes / 1_073_741_824.0)
        fileSizeBytes > 1_048_576 -> "%.1f MB".format(fileSizeBytes / 1_048_576.0)
        else -> "%.0f KB".format(fileSizeBytes / 1024.0)
    }
}
