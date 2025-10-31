package com.twinmind.takehome.ui.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.twinmind.takehome.data.repo.RecordingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordingViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository // Injected for future use
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var secondsElapsed = 0

    fun startRecording() {
        if (uiState.value.isRecording) return

        // TODO: Call repository to start the foreground service

        _uiState.update {
            it.copy(isRecording = true, statusText = "Recording...")
        }

        timerJob = viewModelScope.launch {
            secondsElapsed = 0
            while (true) {
                delay(1000)
                secondsElapsed++
                _uiState.update { it.copy(timerText = formatSeconds(secondsElapsed)) }
            }
        }
    }

    fun stopRecording() {
        timerJob?.cancel()
        // TODO: Call repository to stop the foreground service
        _uiState.update {
            it.copy(
                isRecording = false,
                timerText = "00:00",
                statusText = "Stopped"
            )
        }
    }

    fun onCallPaused() {
        timerJob?.cancel() // Pause the timer
        _uiState.update {
            it.copy(statusText = "Paused – Phone call", isRecording = false)
        }
    }

    private fun formatSeconds(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
