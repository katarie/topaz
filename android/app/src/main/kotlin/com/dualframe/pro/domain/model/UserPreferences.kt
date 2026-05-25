package com.dualframe.pro.domain.model

data class UserPreferences(
    val videoResolution: String = "1080p",
    val videoFps: Int = 30,
    val videoCodec: String = "H264",
    val videoBitrateKbps: Int = 20_000,
    val audioSource: String = "MIC",
    val audioQualityKbps: Int = 256,
    val noiseReduction: Boolean = false,
    val pipPosition: PipPosition = PipPosition.BOTTOM_RIGHT,
    val pipSize: PipSize = PipSize.MEDIUM,
    val pipShape: PipShape = PipShape.RECTANGLE,
    val displayMode: DisplayMode = DisplayMode.PIP,
    val saveFolder: String = "Movies/DualFrame",
    val keepScreenOn: Boolean = true,
    val volumeTriggerRecord: Boolean = false,
    val isProUnlocked: Boolean = false,
    val onboardingDone: Boolean = false,
)

enum class PipPosition { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
enum class PipSize { SMALL, MEDIUM, LARGE }
enum class PipShape { RECTANGLE, CIRCLE, SQUARE }
enum class DisplayMode { PIP, SPLIT, SPLIT_CUSTOM, SOLO }
