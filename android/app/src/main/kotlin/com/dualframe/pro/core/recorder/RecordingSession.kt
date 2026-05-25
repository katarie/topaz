package com.dualframe.pro.core.recorder

data class RecordingSession(
    val backFilePath: String,
    val frontFilePath: String?,
    val outputFilePath: String,
    val startTimeMs: Long = System.currentTimeMillis(),
    var durationMs: Long = 0,
    var isPaused: Boolean = false,
)
