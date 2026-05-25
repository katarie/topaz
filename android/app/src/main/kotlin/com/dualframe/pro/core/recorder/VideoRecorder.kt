package com.dualframe.pro.core.recorder

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.MainThread
import androidx.camera.video.*
import com.dualframe.pro.core.camera.DualCameraController
import com.dualframe.pro.core.storage.MediaStoreManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

sealed class RecorderState {
    object Idle : RecorderState()
    object Preparing : RecorderState()
    object Recording : RecorderState()
    object Paused : RecorderState()
    data class Saving(val progress: Int = 0) : RecorderState()
    data class Error(val message: String) : RecorderState()
    data class Completed(val filePath: String) : RecorderState()
}

@Singleton
class VideoRecorder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraController: DualCameraController,
    private val mediaStoreManager: MediaStoreManager,
) {
    private val _state = MutableStateFlow<RecorderState>(RecorderState.Idle)
    val state: StateFlow<RecorderState> = _state.asStateFlow()

    private var backRecording: Recording? = null
    private var frontRecording: Recording? = null
    private var currentSession: RecordingSession? = null
    private var config: RecordingConfig? = null

    fun startRecording(config: RecordingConfig): Result<Unit> {
        return try {
            _state.value = RecorderState.Preparing
            this.config = config

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "DualFrame_$timestamp"

            backRecording = startCameraRecording(
                capture = cameraController.getBackVideoCapture() ?: throw IllegalStateException("Back camera not ready"),
                fileName = "${fileName}_back",
                folder = config.outputFolder,
            )

            if (cameraController.isDualMode) {
                frontRecording = startCameraRecording(
                    capture = cameraController.getFrontVideoCapture() ?: throw IllegalStateException("Front camera not ready"),
                    fileName = "${fileName}_front",
                    folder = config.outputFolder,
                )
            }

            currentSession = RecordingSession(
                backFilePath = "${config.outputFolder}/${fileName}_back.mp4",
                frontFilePath = if (cameraController.isDualMode) "${config.outputFolder}/${fileName}_front.mp4" else null,
                outputFilePath = "${config.outputFolder}/$fileName.mp4",
            )
            _state.value = RecorderState.Recording
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to start recording")
            _state.value = RecorderState.Error(e.message ?: "Recording failed")
            Result.failure(e)
        }
    }

    @MainThread
    private fun startCameraRecording(
        capture: VideoCapture<Recorder>,
        fileName: String,
        folder: String,
    ): Recording {
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "$fileName.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, folder)
            }
        }

        val mediaStoreOutput = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        )
            .setContentValues(contentValues)
            .build()

        return capture.output
            .prepareRecording(context, mediaStoreOutput)
            .withAudioEnabled()
            .start(androidx.core.content.ContextCompat.getMainExecutor(context)) { event ->
                handleRecordingEvent(event)
            }
    }

    private fun handleRecordingEvent(event: VideoRecordEvent) {
        when (event) {
            is VideoRecordEvent.Start -> {
                Timber.d("Recording started")
            }
            is VideoRecordEvent.Pause -> {
                Timber.d("Recording paused")
            }
            is VideoRecordEvent.Resume -> {
                Timber.d("Recording resumed")
            }
            is VideoRecordEvent.Finalize -> {
                if (event.hasError()) {
                    Timber.e("Recording error: ${event.error}")
                    _state.value = RecorderState.Error("Recording error: ${event.error}")
                } else {
                    val uri = event.outputResults.outputUri
                    Timber.d("Recording saved: $uri")
                    _state.value = RecorderState.Completed(uri.toString())
                }
            }
            else -> {}
        }
    }

    fun pauseRecording() {
        backRecording?.pause()
        frontRecording?.pause()
        currentSession?.isPaused = true
        _state.value = RecorderState.Paused
    }

    fun resumeRecording() {
        backRecording?.resume()
        frontRecording?.resume()
        currentSession?.isPaused = false
        _state.value = RecorderState.Recording
    }

    fun stopRecording(): Result<String> {
        return try {
            _state.value = RecorderState.Saving()
            backRecording?.stop()
            frontRecording?.stop()
            backRecording = null
            frontRecording = null
            val outputPath = currentSession?.outputFilePath ?: ""
            currentSession = null
            Result.success(outputPath)
        } catch (e: Exception) {
            Timber.e(e, "Failed to stop recording")
            _state.value = RecorderState.Error(e.message ?: "Stop failed")
            Result.failure(e)
        }
    }

    fun isRecording(): Boolean = _state.value is RecorderState.Recording
    fun isPaused(): Boolean = _state.value is RecorderState.Paused
}
