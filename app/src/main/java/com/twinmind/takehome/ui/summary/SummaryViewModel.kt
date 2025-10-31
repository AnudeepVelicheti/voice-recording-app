package com.twinmind.takehome.ui.summary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.twinmind.takehome.data.local.RecordingDao
import com.twinmind.takehome.data.repo.SummaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val summaryRepository: SummaryRepository,
    recordingDao: RecordingDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId: String = savedStateHandle.get<String>(SESSION_ID_KEY)!!

    val uiState: StateFlow<SummaryUiState> = recordingDao.getSummaryForSession(sessionId)
        .map { summaryEntity ->
            if (summaryEntity == null) {
                // Not yet started, show loading as we will trigger it in init.
                SummaryUiState(isLoading = true)
            } else {
                when (summaryEntity.status) {
                    "IN_PROGRESS" -> SummaryUiState(isLoading = true)
                    "DONE" -> SummaryUiState(
                        isLoading = false,
                        title = summaryEntity.title,
                        summary = summaryEntity.summary,
                        actionItems = parseList(summaryEntity.actionItems),
                        keyPoints = parseList(summaryEntity.keyPoints),
                        errorMessage = null
                    )
                    "ERROR" -> SummaryUiState(
                        isLoading = false,
                        errorMessage = summaryEntity.errorMessage ?: "An unknown error occurred."
                    )
                    else -> SummaryUiState(
                        isLoading = false,
                        errorMessage = "Unknown summary status: ${summaryEntity.status}"
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SummaryUiState(isLoading = true)
        )

    init {
        viewModelScope.launch {
            // If the summary process hasn't started, kick it off.
            // The repository call will immediately insert an IN_PROGRESS entity,
            // which the uiState flow will collect, putting the UI in a loading state.
            if (recordingDao.getSummaryForSession(sessionId).first() == null) {
                summaryRepository.generateSummary(sessionId)
            }
        }
    }

    fun retry() {
        // TODO: In the final version, this should enqueue a WorkManager job to ensure the operation
        // completes even if the app is killed. For now, we directly call the repository.
        viewModelScope.launch {
            summaryRepository.generateSummary(sessionId)
        }
    }

    private fun parseList(raw: String?): List<String> {
        return raw?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()
    }

    companion object {
        const val SESSION_ID_KEY = "sessionId"
    }
}
