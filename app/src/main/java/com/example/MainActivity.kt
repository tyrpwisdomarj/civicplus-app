package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.AppScreen
import com.example.data.AuthProviderMode
import com.example.data.GoogleAuthHelper
import com.example.ui.components.CivicAppShell
import com.example.ui.components.FloatingAiAssistantSheet
import com.example.ui.screens.*
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CivicTriageTheme
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.SpatialHubViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseUpdate(
    val tagName: String,
    val remoteVersionCode: Int,
    val releaseName: String,
    val downloadUrl: String
)

internal fun extractReleaseVersionCode(tagName: String): Int? =
    Regex("""\d+""").find(tagName.trim())?.value?.toIntOrNull()

internal fun isNewerGitHubRelease(
    tagName: String,
    currentVersionCode: Int = BuildConfig.VERSION_CODE
): Boolean {
    val remoteCode = extractReleaseVersionCode(tagName) ?: return false
    return remoteCode > currentVersionCode
}

object AppUpdateManager {
    suspend fun checkLatestGitHubRelease(
        repoSlug: String = BuildConfig.GITHUB_REPO.ifBlank { "tyrpwisdomarj/civictriage-v2-0.98" },
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): GitHubReleaseUpdate? = withContext(Dispatchers.IO) {
        val cleanedRepo = repoSlug.trim()
        if (cleanedRepo.isBlank() || !cleanedRepo.contains("/")) return@withContext null

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$cleanedRepo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "CivicTriage-LSG-Android")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val remoteCode = extractReleaseVersionCode(tagName) ?: return@withContext null
            if (remoteCode <= currentVersionCode) return@withContext null

            val releaseName = json.optString("name", tagName).ifBlank { tagName }
            val htmlUrl = json.optString("html_url", "https://github.com/$cleanedRepo/releases/latest")
            var apkDownloadUrl = htmlUrl
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val assetUrl = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) && assetUrl.isNotBlank()) {
                        apkDownloadUrl = assetUrl
                        break
                    }
                }
            }

            GitHubReleaseUpdate(
                tagName = tagName,
                remoteVersionCode = remoteCode,
                releaseName = releaseName,
                downloadUrl = apkDownloadUrl
            )
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val civicViewModel: CivicTriageViewModel = viewModel()
            val hubViewModel: SpatialHubViewModel = viewModel()
            val state by civicViewModel.uiState.collectAsStateWithLifecycle()
            val isDark = state.themeMode == AppThemeMode.DARK

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            CivicTriageTheme(themeMode = state.themeMode) {
                CivicTriageApp(
                    viewModel = civicViewModel,
                    hubViewModel = hubViewModel
                )
            }
        }
    }
}

@Composable
private fun CivicTriageApp(
    viewModel: CivicTriageViewModel,
    hubViewModel: SpatialHubViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hubState by hubViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var availableUpdate by remember { mutableStateOf<GitHubReleaseUpdate?>(null) }
    var lastLoggedTravelPnr by remember { mutableStateOf("") }

    // Startup GitHub Releases self-updater check (tyrpwisdomarj/civictriage-v2-0.98)
    LaunchedEffect(Unit) {
        availableUpdate = AppUpdateManager.checkLatestGitHubRelease()
    }

    // Sync active user profile into civic/travel/police forms
    LaunchedEffect(hubState.activeUser?.userId) {
        hubState.activeUser?.let { profile ->
            viewModel.syncUserProfile(profile)
        }
    }

    // Auto-log Kerala 3D IRCTC/KSRTC travel bookings into the Expense Tracker
    LaunchedEffect(state.justBookedTicket?.pnr) {
        val booked = state.justBookedTicket
        if (booked != null && booked.pnr != lastLoggedTravelPnr) {
            lastLoggedTravelPnr = booked.pnr
            hubViewModel.logExpense(
                title = "Travel Ticket: ${booked.serviceName} (${booked.originDistrict}→${booked.destinationDistrict})",
                category = "Travel",
                amountInr = booked.paidFare,
                paymentRef = "PNR ${booked.pnr} · UTR ${booked.utrNumber}"
            )
        }
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(hubState.hubToast) {
        val msg = hubState.hubToast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            hubViewModel.clearHubToast()
        }
    }

    val credentialManager = remember(context) { CredentialManager.create(context) }
    val activeUser = hubState.activeUser
    if (activeUser == null) {
        AuthScreen(
            themeMode = state.themeMode,
            savedProfiles = hubState.savedProfiles,
            onToggleTheme = { viewModel.toggleThemeMode() },
            onGoogleAuthSuccess = { fbUser -> hubViewModel.activateGoogleUser(fbUser) },
            onCreateLocalAccount = { fullName, email, passcode, district, role, track, abhaId ->
                hubViewModel.createLocalAccount(fullName, email, passcode, district, role, track, abhaId)
            },
            onSignInLocalAccount = { email, passcode ->
                hubViewModel.signInLocalAccount(email, passcode)
            },
            onContinueDemoCitizen = { hubViewModel.continueAsDemoCitizen() },
            onQuickSwitchProfile = { profile -> hubViewModel.switchToSavedProfile(profile) }
        )
        return
    }

    // Scope the entire signed-in app shell to activeUser.userId for clean multi-user isolation
    key(activeUser.userId) {
        Box(modifier = Modifier.fillMaxSize()) {
            CivicAppShell(
                state = state,
                hubState = hubState,
                onNavigate = { viewModel.navigateTo(it) },
                onDepartmentFilterClick = { viewModel.filterQueueByDepartmentFromSidebar(it) },
                onLoadDemoData = {
                    viewModel.loadDemoData()
                    hubViewModel.loadSpatialHubDemoData()
                },
                onPrimaryTopCta = { viewModel.resetIntakeAndGoToReport() },
                onOpenAssistant = { viewModel.toggleAssistant(true) },
                onToggleTheme = { viewModel.toggleThemeMode() },
                onSelectThemeMode = { viewModel.setThemeMode(it) },
                onSwitchOrSignOut = {
                    if (activeUser.authMode == AuthProviderMode.GOOGLE_CLOUD) {
                        GoogleAuthHelper.signOutGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { hubViewModel.signOutCurrentSession() }
                        )
                    } else {
                        hubViewModel.signOutCurrentSession()
                    }
                },
                onCheckForUpdates = {
                    scope.launch {
                        viewModel.showToast("Checking GitHub Releases (v${BuildConfig.VERSION_CODE})...")
                        val latest = AppUpdateManager.checkLatestGitHubRelease()
                        if (latest != null) {
                            availableUpdate = latest
                        } else {
                            viewModel.showToast("You're on the latest build (#${BuildConfig.VERSION_CODE}).")
                        }
                    }
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "mainScreenTransition"
                ) { screen ->
                    when (screen) {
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
                        AppScreen.KSMART -> KSmartServicesScreen(
                            hubState = hubState,
                            hubViewModel = hubViewModel,
                            contentPadding = innerPadding,
                            onBack = { viewModel.navigateTo(AppScreen.INTAKE) }
                        )
                        AppScreen.TRAVEL -> Travel3DExplorerScreen(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = innerPadding,
                            activeUserDistrict = activeUser.homeDistrict,
                            activeUserName = activeUser.fullName,
                            onLogTravelExpense = { title, amt, utr ->
                                hubViewModel.logExpense(
                                    title = title,
                                    category = "Travel",
                                    amountInr = amt,
                                    paymentRef = utr
                                )
                            }
                        )
                        AppScreen.HEALTHCARE -> HealthcareHubScreen(
                            hubState = hubState,
                            hubViewModel = hubViewModel,
                            contentPadding = innerPadding,
                            onBack = { viewModel.navigateTo(AppScreen.INTAKE) }
                        )
                        AppScreen.EDUCATION -> EducationJobsScreen(
                            hubState = hubState,
                            hubViewModel = hubViewModel,
                            contentPadding = innerPadding,
                            onBack = { viewModel.navigateTo(AppScreen.INTAKE) }
                        )
                        AppScreen.LIFESTYLE -> LifestyleWeekendScreen(
                            hubState = hubState,
                            hubViewModel = hubViewModel,
                            contentPadding = innerPadding,
                            onBack = { viewModel.navigateTo(AppScreen.INTAKE) }
                        )
                        AppScreen.POLICY -> RoutingPolicyScreen(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = innerPadding
                        )
                    }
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
                hubState = hubState,
                onDismiss = { viewModel.toggleAssistant(false) },
                onSendMessage = { msg, photoUri, photoLabel ->
                    hubViewModel.sendAgenticCoPilotMessage(
                        rawMessage = msg,
                        civicState = state,
                        attachedPhotoUri = photoUri,
                        attachedPhotoLabel = photoLabel,
                        onAutoNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                },
                onNavigateFromCopilot = { dest -> viewModel.navigateTo(dest) },
                onToggleTts = { enabled -> hubViewModel.setCopilotTtsEnabled(enabled) }
            )

            availableUpdate?.let { update ->
                AlertDialog(
                    onDismissRequest = { availableUpdate = null },
                    modifier = Modifier.testTag("github_update_dialog"),
                    title = { Text("Update Available (${update.tagName})") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${update.releaseName} (build #${update.remoteVersionCode}) is ready to download from GitHub Releases.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Installed build: #${BuildConfig.VERSION_CODE}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl))
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    viewModel.showToast("Could not open release link.")
                                }
                                availableUpdate = null
                            },
                            modifier = Modifier.testTag("github_update_download_btn")
                        ) {
                            Text("Download APK")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { availableUpdate = null },
                            modifier = Modifier.testTag("github_update_later_btn")
                        ) {
                            Text("Later")
                        }
                    }
                )
            }
        }
    }
}
