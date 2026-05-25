package com.dualframe.pro.features.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualframe.pro.domain.model.Recording
import com.dualframe.pro.domain.repository.RecordingRepository
import com.dualframe.pro.domain.usecase.GetRecordingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val getRecordingsUseCase: GetRecordingsUseCase,
    private val recordingRepository: RecordingRepository,
) : ViewModel() {

    val recordings: StateFlow<List<Recording>> = getRecordingsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            recordingRepository.deleteRecording(recording.id)
        }
    }

    fun toggleFavorite(recording: Recording) {
        viewModelScope.launch {
            recordingRepository.updateFavorite(recording.id, !recording.isFavorite)
        }
    }
}
