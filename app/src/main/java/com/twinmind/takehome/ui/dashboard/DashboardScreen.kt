package com.twinmind.takehome.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

// --- State Holder ---
data class DashboardUiState(
    val sessions: List<DashboardSessionUi> = emptyList()
)

data class DashboardSessionUi(
    val id: String,
    val title: String,
    val status: String,
    val formattedStartedAt: String
)

// --- Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSessionClick: (String) -> Unit,
    onRecordClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Meetings") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onRecordClick) {
                Icon(Icons.Filled.Mic, contentDescription = "Start Recording")
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(uiState.sessions) { session ->
                ListItem(
                    headlineContent = { Text(session.title) },
                    supportingContent = { Text("Started: ${session.formattedStartedAt}") },
                    trailingContent = { Text(session.status) },
                    modifier = Modifier.clickable { onSessionClick(session.id) }
                )
            }
        }
    }
}

// --- Preview ---
@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    val dummyState = DashboardUiState(
        sessions = listOf(
            DashboardSessionUi(
                id = "1234abcd",
                title = "Morning Standup",
                status = "DONE",
                formattedStartedAt = "10:00 AM"
            ),
            DashboardSessionUi(
                id = "5678efgh",
                title = "Session 5678",
                status = "RECORDING",
                formattedStartedAt = "11:30 AM"
            ),
            DashboardSessionUi(
                id = "9012ijkl",
                title = "Project Brainstorm",
                status = "ERROR",
                formattedStartedAt = "Yesterday"
            )
        )
    )

    MaterialTheme {
        DashboardScreen(
            uiState = dummyState,
            onSessionClick = {},
            onRecordClick = {}
        )
    }
}
