package com.dualframe.pro.data.repository

import com.dualframe.pro.data.database.RecordingDao
import com.dualframe.pro.data.database.entities.toDomain
import com.dualframe.pro.data.database.entities.toEntity
import com.dualframe.pro.domain.model.Recording
import com.dualframe.pro.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordingRepositoryImpl @Inject constructor(
    private val dao: RecordingDao,
) : RecordingRepository {

    override fun getAllRecordings(): Flow<List<Recording>> =
        dao.getAllRecordings().map { list -> list.map { it.toDomain() } }

    override suspend fun getRecordingById(id: Long): Recording? =
        dao.getById(id)?.toDomain()

    override suspend fun insertRecording(recording: Recording): Long =
        dao.insert(recording.toEntity())

    override suspend fun deleteRecording(id: Long) = dao.deleteById(id)

    override suspend fun updateFavorite(id: Long, isFavorite: Boolean) =
        dao.updateFavorite(id, isFavorite)

    override suspend fun updateThumbnail(id: Long, thumbnailPath: String) =
        dao.updateThumbnail(id, thumbnailPath)
}
