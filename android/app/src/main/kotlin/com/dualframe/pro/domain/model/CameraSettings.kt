package com.dualframe.pro.domain.model

data class CameraSettings(
    val resolution: VideoResolution = VideoResolution.RESOLUTION_1080P,
    val fps: Int = 30,
    val codec: VideoCodec = VideoCodec.H264,
    val bitrateKbps: Int = 20_000,
    val stabilizationEnabled: Boolean = true,
    val iso: Int? = null,
    val exposureEv: Float? = null,
    val whiteBalanceKelvin: Int? = null,
    val focusPercent: Int? = null,
    val shutterSpeedNanos: Long? = null,
)

enum class VideoResolution(val label: String, val width: Int, val height: Int, val requiresPro: Boolean) {
    RESOLUTION_480P("480p", 854, 480, false),
    RESOLUTION_720P("720p", 1280, 720, false),
    RESOLUTION_1080P("1080p", 1920, 1080, true),
    RESOLUTION_4K("4K", 3840, 2160, true),
}

enum class VideoCodec(val label: String, val mimeType: String) {
    H264("H.264", "video/avc"),
    H265("H.265 (HEVC)", "video/hevc"),
}

data class AudioSettings(
    val source: AudioSource = AudioSource.MIC,
    val qualityKbps: Int = 256,
    val noiseReduction: Boolean = false,
    val gainDb: Float = 0f,
)

enum class AudioSource(val label: String) {
    MIC("Built-in Mic"),
    EXTERNAL("External Mic"),
    BLUETOOTH("Bluetooth"),
}
