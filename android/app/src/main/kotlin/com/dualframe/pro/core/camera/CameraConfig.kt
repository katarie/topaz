package com.dualframe.pro.core.camera

import com.dualframe.pro.domain.model.VideoResolution

data class CameraConfig(
    val resolution: VideoResolution = VideoResolution.RESOLUTION_1080P,
    val fps: Int = 30,
    val enableEis: Boolean = true,
    val iso: Int? = null,
    val exposureEv: Float? = null,
    val whiteBalanceKelvin: Int? = null,
    val focusPercent: Int? = null,
) {
    val videoWidth: Int get() = resolution.width
    val videoHeight: Int get() = resolution.height
}
