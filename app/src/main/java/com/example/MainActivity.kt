package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.AppScreen
import com.example.ui.components.CivicAppShell
import com.example.ui.components.FloatingAiAssistantSheet
import com.example.ui.screens.*
import com.example.ui.theme.CivicTriageTheme
import com.example.viewmodel.CivicTriageViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            CivicTriageTheme {
                CivicTriageApp()
            }
        }
    }
}

@Composable
private fun CivicTriageApp(
    viewModel: CivicTriageViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CivicAppShell(
            state = state,
            onNavigate = { viewModel.navigateTo(it) },
            onDepartmentFilterClick = { viewModel.filterQueueByDepartmentFromSidebar(it) },
            onLoadDemoData = { viewModel.loadDemoData() },
            onPrimaryTopCta = { viewModel.resetIntakeAndGoToReport() },
            onOpenAssistant = { viewModel.toggleAssistant(true) }
        ) { innerPadding ->
            when (state.currentScreen) {
                AppScreen.INTAKE -> CitizenReportScreen(
                    state = state,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
                AppScreen.QUEUE -> OfficerDashboardScreen(
                    state = state,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
                AppScreen.POLICE -> PoliceSafetyScreen(
                    state = state,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
                AppScreen.TRAVEL -> Travel3DExplorerScreen(
                    state = state,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
                AppScreen.POLICY -> RoutingPolicyScreen(
                    state = state,
                    viewModel = viewModel,
                    contentPadding = innerPadding
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp)
        )

        FloatingAiAssistantSheet(
            state = state,
            onDismiss = { viewModel.toggleAssistant(false) },
            onSendMessage = { viewModel.sendAssistantMessage(it) }
        )
    }
}
