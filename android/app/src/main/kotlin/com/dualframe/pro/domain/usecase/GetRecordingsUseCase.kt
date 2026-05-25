package com.dualframe.pro.domain.usecase

import com.dualframe.pro.domain.model.Recording
import com.dualframe.pro.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecordingsUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository,
) {
    operator fun invoke(): Flow<List<Recording>> = recordingRepository.getAllRecordings()
}
