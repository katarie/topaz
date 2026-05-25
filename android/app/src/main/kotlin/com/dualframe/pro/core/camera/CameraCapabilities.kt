package com.dualframe.pro.core.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

data class CameraInfo(
    val id: String,
    val isFront: Boolean,
    val supportedResolutions: List<Pair<Int, Int>>,
    val maxFps: Int,
    val hasManualControls: Boolean,
    val hasEis: Boolean,
)

@Singleton
class CameraCapabilities @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    var frontCamera: CameraInfo? = null
        private set
    var backCamera: CameraInfo? = null
        private set
    var isDualCameraSupported: Boolean = false
        private set

    fun detect() {
        try {
            val cameraIds = cameraManager.cameraIdList
            for (id in cameraIds) {
                val chars = cameraManager.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING) ?: continue
                val info = buildCameraInfo(id, chars, facing)
                when (facing) {
                    CameraCharacteristics.LENS_FACING_FRONT -> frontCamera = info
                    CameraCharacteristics.LENS_FACING_BACK -> backCamera = info
                }
            }
            isDualCameraSupported = checkDualSupport()
            Timber.d("Camera detection: front=${frontCamera?.id}, back=${backCamera?.id}, dual=$isDualCameraSupported")
        } catch (e: Exception) {
            Timber.e(e, "Camera detection failed")
        }
    }

    private fun buildCameraInfo(id: String, chars: CameraCharacteristics, facing: Int): CameraInfo {
        val streamConfigMap = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        val resolutions = streamConfigMap
            ?.getOutputSizes(android.media.MediaRecorder::class.java)
            ?.map { it.width to it.height }
            ?: emptyList()

        val fpsRanges = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES) ?: emptyArray()
        val maxFps = fpsRanges.maxOfOrNull { it.upper } ?: 30

        val capabilities = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
        val hasManualControls = CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR in capabilities

        val availableModes = chars.get(CameraCharacteristics.CONTROL_VIDEO_STABILIZATION_MODE) != null
        val eisAvailable = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION) != null || availableModes

        return CameraInfo(
            id = id,
            isFront = facing == CameraCharacteristics.LENS_FACING_FRONT,
            supportedResolutions = resolutions,
            maxFps = maxFps,
            hasManualControls = hasManualControls,
            hasEis = eisAvailable,
        )
    }

    private fun checkDualSupport(): Boolean {
        if (frontCamera == null || backCamera == null) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false

        return try {
            val cameraIds = cameraManager.cameraIdList
            for (id in cameraIds) {
                val chars = cameraManager.getCameraCharacteristics(id)
                val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: continue
                if (CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA in caps) {
                    return true
                }
            }
            // Fallback: try to determine by concurrent camera support
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cameraManager.concurrentCameraIds.isNotEmpty()
            } else {
                // On Android 9+, we attempt concurrent opening; detection is best-effort
                true
            }
        } catch (e: Exception) {
            Timber.w(e, "Dual camera support check failed, assuming supported")
            true
        }
    }

    fun supportsResolution(width: Int, height: Int, useBack: Boolean = true): Boolean {
        val camera = if (useBack) backCamera else frontCamera ?: return false
        return camera?.supportedResolutions?.any { (w, h) -> w >= width && h >= height } ?: false
    }
}
