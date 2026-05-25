package com.dualframe.pro.domain.repository

import com.dualframe.pro.domain.model.Recording
import kotlinx.coroutines.flow.Flow

interface RecordingRepository {
    fun getAllRecordings(): Flow<List<Recording>>
    suspend fun getRecordingById(id: Long): Recording?
    suspend fun insertRecording(recording: Recording): Long
    suspend fun deleteRecording(id: Long)
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)
    suspend fun updateThumbnail(id: Long, thumbnailPath: String)
}
