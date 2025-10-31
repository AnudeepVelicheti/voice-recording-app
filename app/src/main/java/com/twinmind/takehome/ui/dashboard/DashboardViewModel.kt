package com.twinmind.takehome.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.twinmind.takehome.data.repo.RecordingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    recordingRepository: RecordingRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = recordingRepository.getAllSessions()
        .map { sessions ->
            val uiSessions = sessions.map { entity ->
                DashboardSessionUi(
                    id = entity.sessionId,
                    title = entity.title ?: "Session ${entity.sessionId.take(4)}",
                    status = entity.status,
                    formattedStartedAt = formatTimestamp(entity.startedAt)
                )
            }
            DashboardUiState(sessions = uiSessions)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DashboardUiState()
        )

    private fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
