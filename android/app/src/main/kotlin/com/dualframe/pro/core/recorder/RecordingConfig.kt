package com.dualframe.pro.core.recorder

import com.dualframe.pro.domain.model.UserPreferences
import com.dualframe.pro.domain.model.VideoResolution

data class RecordingConfig(
    val resolution: VideoResolution,
    val fps: Int,
    val bitrateKbps: Int,
    val audioQualityKbps: Int,
    val noiseReduction: Boolean,
    val isPro: Boolean,
    val maxDurationMs: Long,
    val addWatermark: Boolean,
    val outputFolder: String,
) {
    companion object {
        private const val FREE_MAX_DURATION_MS = 5 * 60 * 1000L

        fun fromPreferences(prefs: UserPreferences): RecordingConfig {
            val isPro = prefs.isProUnlocked
            val resolution = if (isPro) {
                VideoResolution.entries.find { it.label == prefs.videoResolution }
                    ?: VideoResolution.RESOLUTION_1080P
            } else {
                VideoResolution.RESOLUTION_720P
            }
            return RecordingConfig(
                resolution = resolution,
                fps = prefs.videoFps,
                bitrateKbps = prefs.videoBitrateKbps,
                audioQualityKbps = prefs.audioQualityKbps,
                noiseReduction = prefs.noiseReduction,
                isPro = isPro,
                maxDurationMs = if (isPro) Long.MAX_VALUE else FREE_MAX_DURATION_MS,
                addWatermark = !isPro,
                outputFolder = prefs.saveFolder,
            )
        }
    }
}
