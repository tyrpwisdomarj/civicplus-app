package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthScreen(
    themeMode: AppThemeMode,
    savedProfiles: List<UserAccountProfile>,
    onToggleTheme: () -> Unit,
    onGoogleAuthSuccess: (FirebaseUser) -> Unit,
    onCreateLocalAccount: (fullName: String, email: String, passcode: String, district: String, role: AccountRole, track: String, abhaId: String) -> String?,
    onSignInLocalAccount: (email: String, passcode: String) -> String?,
    onContinueDemoCitizen: () -> Unit,
    onQuickSwitchProfile: (UserAccountProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isCreateTab by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var passcode by remember { mutableStateOf("") }
    var homeDistrict by remember { mutableStateOf("Pathanamthitta, Kerala") }
    var role by remember { mutableStateOf(AccountRole.CITIZEN) }
    var academicTrack by remember { mutableStateOf("B.Tech Computer Science / Kerala PSC") }
    var abhaId by remember { mutableStateOf("") }
    var districtMenuOpen by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isDark = themeMode == AppThemeMode.DARK

    DaylightCanvasBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar row with Brand & Theme Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(PeriwinklePrimary, PeriwinkleBorder, CivicTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(24.dp))
                    }
                    Column {
                        Text("CivicTriage LSG", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                        Text("Spatial Civic, Travel, Health & Life OS", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Surface(
                    onClick = onToggleTheme,
                    shape = RoundedCornerShape(999.dp),
                    color = FrostedCardWhite,
                    border = BorderStroke(1.dp, CardBorderSlate),
                    modifier = Modifier.testTag("auth_theme_toggle_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = if (isDark) HighAmber else DeepSlateInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isDark) "Dark" else "Light",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Hero Periwinkle Liquid Glass Banner
            PeriwinkleSectionHeader(
                breadcrumb = "CivicTriage Spatial Vault › Identity",
                title = "Sign In or Create Account",
                subtitle = "Every account unlocks an isolated vault for Civic Tickets, Travel PNRs, Hospital OP Slips, Study Plans, Jobs, Food Orders & Expenses.",
                icon = Icons.Filled.Shield,
                badgeText = "Isolated Vault"
            )

            // 1. Primary Google Sign-In + Demo Citizen Card
            LiquidGlassCard(cornerRadius = 22.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CLOUD SYNC OR INSTANT DEMO", style = MaterialTheme.typography.labelSmall.copy(color = SubtleSlateInk))

                    ObsidianGlassCtaButton(
                        text = if (isGoogleLoading) "Connecting to Google..." else "Sign in with Google (Cloud Sync)",
                        icon = Icons.Filled.AccountCircle,
                        isLoading = isGoogleLoading,
                        onClick = {
                            errorMessage = null
                            isGoogleLoading = true
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { user ->
                                    isGoogleLoading = false
                                    onGoogleAuthSuccess(user)
                                },
                                onAuthError = { msg ->
                                    isGoogleLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isGoogleLoading = false
                                }
                            )
                        },
                        testTagName = "google_sign_in_button",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = onContinueDemoCitizen,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.5.dp, PeriwinkleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("continue_demo_citizen_btn")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = PeriwinkleInk, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Continue as Demo Citizen (Pathanamthitta)",
                            style = MaterialTheme.typography.labelLarge.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // 2. Saved Local Profiles Quick Switcher
            if (savedProfiles.isNotEmpty()) {
                LiquidGlassCard(cornerRadius = 20.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SAVED PROFILES ON THIS DEVICE", style = MaterialTheme.typography.labelSmall.copy(color = SubtleSlateInk))
                        savedProfiles.take(4).forEach { profile ->
                            Surface(
                                onClick = { onQuickSwitchProfile(profile) },
                                shape = RoundedCornerShape(14.dp),
                                color = SoftSlateSurface,
                                border = BorderStroke(1.dp, CardBorderSlate),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quick_profile_${profile.userId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(PeriwinkleAuraBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = profile.fullName.take(2).uppercase(),
                                            style = MaterialTheme.typography.labelLarge.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(profile.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text("${profile.homeDistrict} · ${profile.role.label}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    StatusPill(profile.authMode.label.substringBefore(" "), PeriwinkleInk, PeriwinkleSoftBg)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Local Multi-Profile Email / Passcode Vault
            LiquidGlassCard(cornerRadius = 22.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PeriwinkleFilterChip(
                            label = "Local Sign In",
                            selected = !isCreateTab,
                            onClick = { isCreateTab = false; errorMessage = null },
                            icon = Icons.Filled.Login,
                            testTagName = "auth_tab_signin",
                            modifier = Modifier.weight(1f)
                        )
                        PeriwinkleFilterChip(
                            label = "Create Profile",
                            selected = isCreateTab,
                            onClick = { isCreateTab = true; errorMessage = null },
                            icon = Icons.Filled.PersonAdd,
                            testTagName = "auth_tab_create",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    AnimatedContent(targetState = isCreateTab, label = "authFormMode") { createMode ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (createMode) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("auth_fullname_input")
                                )
                            }
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                            )
                            OutlinedTextField(
                                value = passcode,
                                onValueChange = { passcode = it },
                                label = { Text("Local Vault Passcode (4+ chars)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("auth_passcode_input")
                            )

                            if (createMode) {
                                // Home District Selector (defaults to Pathanamthitta, Kerala)
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = homeDistrict,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Home District") },
                                        trailingIcon = {
                                            IconButton(onClick = { districtMenuOpen = true }) {
                                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select home district")
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { districtMenuOpen = true }
                                    )
                                    DropdownMenu(
                                        expanded = districtMenuOpen,
                                        onDismissRequest = { districtMenuOpen = false }
                                    ) {
                                        SpatialCatalog.keralaDistrictNames.forEach { d ->
                                            DropdownMenuItem(
                                                text = { Text(d) },
                                                onClick = {
                                                    homeDistrict = d
                                                    districtMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // Role selector
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AccountRole.entries.forEach { r ->
                                        PeriwinkleFilterChip(
                                            label = r.label,
                                            selected = role == r,
                                            onClick = { role = r },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = academicTrack,
                                    onValueChange = { academicTrack = it },
                                    label = { Text("Academic / Career Track (for SOP & Jobs autofill)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = abhaId,
                                    onValueChange = { abhaId = it },
                                    label = { Text("14-digit ABHA Health ID (Optional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (!errorMessage.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CriticalSoftBg,
                                    border = BorderStroke(1.dp, CriticalBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            ObsidianGlassCtaButton(
                                text = if (createMode) "Create Isolated Account" else "Sign In to Local Vault",
                                icon = if (createMode) Icons.Filled.PersonAdd else Icons.Filled.LockOpen,
                                onClick = {
                                    errorMessage = if (createMode) {
                                        onCreateLocalAccount(fullName, email, passcode, homeDistrict, role, academicTrack, abhaId)
                                    } else {
                                        onSignInLocalAccount(email, passcode)
                                    }
                                },
                                testTagName = if (createMode) "auth_create_submit_btn" else "auth_signin_submit_btn",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
