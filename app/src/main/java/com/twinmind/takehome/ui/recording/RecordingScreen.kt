package com.twinmind.takehome.ui.recording

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// --- State Holder ---
data class RecordingUiState(
    val isRecording: Boolean = false,
    val timerText: String = "00:00",
    val statusText: String = "Stopped"
)

// --- Screen ---
@Composable
fun RecordingScreen(
    state: RecordingUiState,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = state.timerText,
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = state.statusText,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (state.isRecording) {
                    onStop()
                } else {
                    onStart()
                }
            }
        ) {
            Text(if (state.isRecording) "Stop recording" else "Start recording")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBack) {
            Text("Back to dashboard")
        }
    }
}

// --- Previews ---
@Preview(name = "Recording State", showBackground = true)
@Composable
private fun RecordingScreenRecordingPreview() {
    val recordingState = RecordingUiState(
        isRecording = true,
        timerText = "00:15",
        statusText = "Recording..."
    )
    MaterialTheme {
        RecordingScreen(
            state = recordingState,
            onStart = {},
            onStop = {},
            onBack = {}
        )
    }
}

@Preview(name = "Stopped State", showBackground = true)
@Composable
private fun RecordingScreenStoppedPreview() {
    val stoppedState = RecordingUiState(
        isRecording = false,
        timerText = "00:00",
        statusText = "Ready to record"
    )
    MaterialTheme {
        RecordingScreen(
            state = stoppedState,
            onStart = {},
            onStop = {},
            onBack = {}
        )
    }
}
