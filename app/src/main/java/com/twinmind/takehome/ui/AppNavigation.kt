package com.twinmind.takehome.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.twinmind.takehome.ui.dashboard.DashboardScreen
import com.twinmind.takehome.ui.dashboard.DashboardViewModel
import com.twinmind.takehome.ui.recording.RecordingScreen
import com.twinmind.takehome.ui.recording.RecordingViewModel
import com.twinmind.takehome.ui.summary.SummaryScreen
import com.twinmind.takehome.ui.summary.SummaryViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            val viewModel: DashboardViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            DashboardScreen(
                uiState = uiState,
                onSessionClick = { sessionId ->
                    navController.navigate("summary/$sessionId")
                },
                onRecordClick = { navController.navigate("recording") }
            )
        }

        composable("recording") {
            val viewModel: RecordingViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            RecordingScreen(
                state = uiState,
                onStart = viewModel::startRecording,
                onStop = viewModel::stopRecording,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "summary/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) {
            val viewModel: SummaryViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            SummaryScreen(
                state = uiState,
                onRetry = viewModel::retry,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
