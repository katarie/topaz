package com.dualframe.pro.domain.usecase

import com.dualframe.pro.core.recorder.RecordingConfig
import com.dualframe.pro.core.recorder.VideoRecorder
import com.dualframe.pro.domain.model.UserPreferences
import com.dualframe.pro.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class StartDualRecordingUseCase @Inject constructor(
    private val videoRecorder: VideoRecorder,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        val prefs = settingsRepository.getUserPreferences().first()
        val config = RecordingConfig.fromPreferences(prefs)
        return videoRecorder.startRecording(config)
    }
}
