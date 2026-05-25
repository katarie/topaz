package com.dualframe.pro.domain.usecase

import com.dualframe.pro.core.recorder.VideoRecorder
import javax.inject.Inject

class StopRecordingUseCase @Inject constructor(
    private val videoRecorder: VideoRecorder,
) {
    suspend operator fun invoke(): Result<String> = videoRecorder.stopRecording()
}
