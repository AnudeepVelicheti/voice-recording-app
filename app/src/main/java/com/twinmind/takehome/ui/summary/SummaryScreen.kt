package com.twinmind.takehome.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// --- State Holder ---
data class SummaryUiState(
    val isLoading: Boolean = false,
    val title: String? = null,
    val summary: String? = null,
    val actionItems: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val errorMessage: String? = null
)

// --- Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    state: SummaryUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title ?: "Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Generating summary…")
                    }
                }
                state.errorMessage != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }
                else -> {
                    SummaryContent(state)
                }
            }
        }
    }
}

@Composable
private fun SummaryContent(state: SummaryUiState) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SummarySectionCard(title = "Summary") {
                state.summary?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            SummarySectionCard(title = "Action Items") {
                BulletedList(items = state.actionItems)
            }
        }
        item {
            SummarySectionCard(title = "Key Points") {
                BulletedList(items = state.keyPoints)
            }
        }
    }
}

@Composable
private fun SummarySectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun BulletedList(items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { item ->
            Row {
                Text("• ", style = MaterialTheme.typography.bodyLarge)
                Text(item, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}


// --- Previews ---
@Preview(name = "Success State", showBackground = true)
@Composable
private fun SummaryScreenSuccessPreview() {
    val successState = SummaryUiState(
        isLoading = false,
        title = "Team Sync - Q3 Roadmap",
        summary = "The team discussed the upcoming Q3 roadmap, focusing on the 'Phoenix' project launch. Key deadlines were set and resources allocated. Sarah will lead the UI/UX redesign efforts.",
        actionItems = listOf(
            "Finalize the component spec by Friday (Mark)",
            "Send out the updated timeline to stakeholders (Alice)",
            "Schedule a follow-up meeting for next week (Sarah)"
        ),
        keyPoints = listOf(
            "Phoenix project is the main priority for Q3.",
            "Marketing budget has been approved.",
            "Initial user feedback on the prototype is positive."
        ),
        errorMessage = null
    )

    MaterialTheme {
        SummaryScreen(state = successState, onRetry = {}, onBack = {})
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun SummaryScreenLoadingPreview() {
    val loadingState = SummaryUiState(isLoading = true)

    MaterialTheme {
        SummaryScreen(state = loadingState, onRetry = {}, onBack = {})
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun SummaryScreenErrorPreview() {
    val errorState = SummaryUiState(
        isLoading = false,
        errorMessage = "Failed to generate summary. Please check your network connection."
    )

    MaterialTheme {
        SummaryScreen(state = errorState, onRetry = {}, onBack = {})
    }
}
