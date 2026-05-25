package com.dualframe.pro.core.camera

import android.content.Context
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

sealed class DualCameraState {
    object Uninitialized : DualCameraState()
    object Initializing : DualCameraState()
    data class Ready(val isDual: Boolean) : DualCameraState()
    data class Error(val message: String) : DualCameraState()
}

@Singleton
class DualCameraController @Inject constructor(
    @ApplicationContext private val context: Context,
    val capabilities: CameraCapabilities,
) {
    private val _state = MutableStateFlow<DualCameraState>(DualCameraState.Uninitialized)
    val state: StateFlow<DualCameraState> = _state.asStateFlow()

    private var cameraProvider: ProcessCameraProvider? = null
    private var backPreview: Preview? = null
    private var frontPreview: Preview? = null
    private var backVideoCapture: VideoCapture<Recorder>? = null
    private var frontVideoCapture: VideoCapture<Recorder>? = null
    private var backCamera: Camera? = null
    private var frontCamera: Camera? = null

    var isDualMode: Boolean = false
        private set

    suspend fun initialize(
        lifecycleOwner: LifecycleOwner,
        backPreviewView: PreviewView,
        frontPreviewView: PreviewView?,
        config: CameraConfig,
    ) {
        _state.value = DualCameraState.Initializing
        capabilities.detect()

        try {
            cameraProvider = getCameraProvider()
            cameraProvider?.unbindAll()

            val qualitySelector = buildQualitySelector(config)
            backPreview = Preview.Builder().build().also {
                it.setSurfaceProvider(backPreviewView.surfaceProvider)
            }

            val backRecorder = Recorder.Builder()
                .setQualitySelector(qualitySelector)
                .build()
            backVideoCapture = VideoCapture.withOutput(backRecorder)

            if (capabilities.isDualCameraSupported && frontPreviewView != null) {
                tryBindDual(lifecycleOwner, frontPreviewView, qualitySelector)
            } else {
                bindSingle(lifecycleOwner)
                isDualMode = false
                _state.value = DualCameraState.Ready(isDual = false)
            }
        } catch (e: Exception) {
            Timber.e(e, "Camera initialization failed")
            _state.value = DualCameraState.Error(e.message ?: "Unknown camera error")
        }
    }

    private fun tryBindDual(
        lifecycleOwner: LifecycleOwner,
        frontPreviewView: PreviewView,
        qualitySelector: QualitySelector,
    ) {
        try {
            frontPreview = Preview.Builder().build().also {
                it.setSurfaceProvider(frontPreviewView.surfaceProvider)
            }
            val frontRecorder = Recorder.Builder()
                .setQualitySelector(qualitySelector)
                .build()
            frontVideoCapture = VideoCapture.withOutput(frontRecorder)

            val backSelector = CameraSelector.DEFAULT_BACK_CAMERA
            val frontSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            backCamera = cameraProvider?.bindToLifecycle(
                lifecycleOwner, backSelector, backPreview, backVideoCapture
            )
            frontCamera = cameraProvider?.bindToLifecycle(
                lifecycleOwner, frontSelector, frontPreview, frontVideoCapture
            )

            isDualMode = true
            _state.value = DualCameraState.Ready(isDual = true)
            Timber.d("Dual camera binding successful")
        } catch (e: Exception) {
            Timber.w(e, "Dual camera binding failed, falling back to single")
            bindSingle(lifecycleOwner)
            isDualMode = false
            _state.value = DualCameraState.Ready(isDual = false)
        }
    }

    private fun bindSingle(lifecycleOwner: LifecycleOwner) {
        val backSelector = CameraSelector.DEFAULT_BACK_CAMERA
        backCamera = cameraProvider?.bindToLifecycle(
            lifecycleOwner, backSelector, backPreview, backVideoCapture
        )
    }

    fun getBackVideoCapture(): VideoCapture<Recorder>? = backVideoCapture
    fun getFrontVideoCapture(): VideoCapture<Recorder>? = frontVideoCapture

    fun setZoom(zoomRatio: Float) {
        backCamera?.cameraControl?.setZoomRatio(zoomRatio)
    }

    fun setFocus(x: Float, y: Float) {
        val point = MeteringPointFactory.getDefaultPointFactory().createPoint(x, y)
        val action = FocusMeteringAction.Builder(point).build()
        backCamera?.cameraControl?.startFocusAndMetering(action)
    }

    fun setExposure(ev: Int) {
        backCamera?.cameraControl?.setExposureCompensationIndex(ev)
    }

    fun release() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        backCamera = null
        frontCamera = null
        _state.value = DualCameraState.Uninitialized
    }

    private suspend fun getCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { cont ->
            ProcessCameraProvider.getInstance(context).also { future ->
                future.addListener(
                    { cont.resume(future.get()) },
                    ContextCompat.getMainExecutor(context)
                )
            }
        }

    private fun buildQualitySelector(config: CameraConfig): QualitySelector {
        val quality = when {
            config.videoHeight >= 2160 -> Quality.UHD
            config.videoHeight >= 1080 -> Quality.FHD
            config.videoHeight >= 720 -> Quality.HD
            else -> Quality.SD
        }
        return QualitySelector.from(
            quality,
            FallbackStrategy.higherQualityOrLowerThan(Quality.SD)
        )
    }
}
