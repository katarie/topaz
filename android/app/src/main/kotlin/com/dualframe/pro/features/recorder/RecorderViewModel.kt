package com.dualframe.pro.features.recorder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualframe.pro.core.audio.AudioMonitor
import com.dualframe.pro.core.camera.DualCameraController
import com.dualframe.pro.core.camera.DualCameraState
import com.dualframe.pro.core.recorder.RecorderState
import com.dualframe.pro.core.recorder.VideoRecorder
import com.dualframe.pro.core.storage.MediaStoreManager
import com.dualframe.pro.domain.model.DisplayMode
import com.dualframe.pro.domain.repository.RecordingRepository
import com.dualframe.pro.domain.repository.SettingsRepository
import com.dualframe.pro.domain.usecase.StartDualRecordingUseCase
import com.dualframe.pro.domain.usecase.StopRecordingUseCase
import com.dualframe.pro.domain.usecase.VerifyProStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

@HiltViewModel
class RecorderViewModel @Inject constructor(
    val cameraController: DualCameraController,
    private val videoRecorder: VideoRecorder,
    private val audioMonitor: AudioMonitor,
    private val mediaStoreManager: MediaStoreManager,
    private val settingsRepository: SettingsRepository,
    private val recordingRepository: RecordingRepository,
    private val startDualRecordingUseCase: StartDualRecordingUseCase,
    private val stopRecordingUseCase: StopRecordingUseCase,
    private val verifyProStatusUseCase: VerifyProStatusUseCase,
) : ViewModel() {

    val recorderState: StateFlow<RecorderState> = videoRecorder.state
    val cameraState: StateFlow<DualCameraState> = cameraController.state
    val audioLevel: StateFlow<Float> = audioMonitor.levelDb
    val isPro: StateFlow<Boolean> = verifyProStatusUseCase()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val preferences = settingsRepository.getUserPreferences()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _recordingDurationMs = MutableStateFlow(0L)
    val recordingDurationMs: StateFlow<Long> = _recordingDurationMs.asStateFlow()

    private val _displayMode = MutableStateFlow(DisplayMode.PIP)
    val displayMode: StateFlow<DisplayMode> = _displayMode.asStateFlow()

    private val _storageAvailableBytes = MutableStateFlow(Long.MAX_VALUE)
    val storageAvailableBytes: StateFlow<Long> = _storageAvailableBytes.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                prefs?.displayMode?.let { _displayMode.value = it }
            }
        }
        viewModelScope.launch {
            recorderState.collect { state ->
                when (state) {
                    is RecorderState.Recording -> startTimer()
                    is RecorderState.Paused -> stopTimer()
                    is RecorderState.Completed -> {
                        stopTimer()
                        _recordingDurationMs.value = 0L
                        audioMonitor.stopMonitoring()
                    }
                    is RecorderState.Idle -> {
                        stopTimer()
                        _recordingDurationMs.value = 0L
                    }
                    else -> {}
                }
            }
        }
        refreshStorage()
    }

    fun startRecording() {
        if (!mediaStoreManager.isStorageSufficient()) {
            _snackbarMessage.value = "Storage too low to start recording"
            return
        }
        viewModelScope.launch {
            audioMonitor.startMonitoring()
            val result = startDualRecordingUseCase()
            if (result.isFailure) {
                _snackbarMessage.value = "Failed to start recording: ${result.exceptionOrNull()?.message}"
                audioMonitor.stopMonitoring()
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            val result = stopRecordingUseCase()
            if (result.isSuccess) {
                Timber.d("Recording stopped: ${result.getOrNull()}")
            } else {
                _snackbarMessage.value = "Failed to stop recording"
            }
        }
    }

    fun pauseRecording() = videoRecorder.pauseRecording()
    fun resumeRecording() = videoRecorder.resumeRecording()

    fun setDisplayMode(mode: DisplayMode) {
        _displayMode.value = mode
        viewModelScope.launch {
            val currentPrefs = preferences.value ?: return@launch
            settingsRepository.updatePreferences(currentPrefs.copy(displayMode = mode))
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _recordingDurationMs.value += 1000

                val maxDuration = if (isPro.value) Long.MAX_VALUE else 5 * 60 * 1000L
                if (_recordingDurationMs.value >= maxDuration) {
                    stopRecording()
                    _snackbarMessage.value = "Recording limit reached — upgrade to PRO for unlimited duration"
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun refreshStorage() {
        viewModelScope.launch {
            _storageAvailableBytes.value = mediaStoreManager.getAvailableStorageBytes()
        }
    }

    override fun onCleared() {
        stopTimer()
        audioMonitor.stopMonitoring()
        super.onCleared()
    }
}
