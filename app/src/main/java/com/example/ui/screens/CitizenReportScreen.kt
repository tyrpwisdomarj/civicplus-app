package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState
import kotlinx.coroutines.delay

@Composable
fun CitizenReportScreen(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    contentPadding: PaddingValues
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Full 5-Column Kerala 24x7 Emergency Helpline Strip
        EmergencyHelplineStrip(compact = false)

        // Direct 1-Tap Quick Launch Banner for Travel & 3D Explorer, AI Guide & UPI Ticket Booking
        Surface(
            onClick = { viewModel.navigateTo(AppScreen.TRAVEL) },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, EmeraldBorder),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("landing_open_travel_3d_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(EmeraldSoftBg, SkySoftBg, HighSoftBg)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(EmeraldPrimary, SkyBluePrimary, HighAmber))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Public,
                        contentDescription = "Travel & 3D Explorer",
                        tint = DaylightPureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Travel & 3D Kerala Explorer · AI Guide & ₹1 UPI Booking",
                        style = MaterialTheme.typography.titleSmall.copy(color = DeepSlateInk, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Interactive 3D map, corridor hazards (${state.corridorHazards.size}), 3D seat selector & QR e-tickets",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CivicTeal
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            "Open 3D",
                            style = MaterialTheme.typography.labelMedium.copy(color = DaylightPureWhite, fontWeight = FontWeight.Bold)
                        )
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = DaylightPureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Responsive 2-column split on wide screens (5/12 Intake Form, 7/12 Result Panel), stacked on mobile
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 820.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    CitizenIntakeFormColumn(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.weight(5f)
                    )
                    TriageResultPanel(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.weight(7f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CitizenIntakeFormColumn(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TriageResultPanel(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        Spacer(Modifier.height(76.dp))
    }
}

@Composable
private fun CitizenIntakeFormColumn(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val label = uri.lastPathSegment?.substringAfterLast('/') ?: "citizen_photo.jpg"
            viewModel.setIntakePhoto(uri.toString(), label)
        }
    }

    FrostedCivicCard(modifier = modifier) {
        // 1. Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(EmeraldPrimary, CivicTeal, SkyCyanBright))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = DaylightPureWhite)
            }
            Column {
                Text("Citizen Multimodal Civic Intake", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Upload a hazard photo + report in English, Malayalam, or Manglish for instant K-SMART triage.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 2. 1-Click Test Scenarios Strip (5 quick-fill buttons)
        Text(
            "1-CLICK TEST SCENARIOS",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, color = SubtleSlateInk)
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SeedDataFactory.citizenScenarios.forEach { scenario ->
                val isSelected = state.intakePhotoKeyOrUri == scenario.photoKey
                Surface(
                    onClick = { viewModel.applyCitizenScenario(scenario) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) scenario.badgeColor.copy(alpha = 0.14f) else SoftSlateSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) scenario.badgeColor else CardBorderSlate
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("scenario_chip_${scenario.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = scenario.shortTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.sp,
                                color = if (isSelected) scenario.badgeColor else DeepSlateInk
                            )
                        )
                        Text(
                            text = scenario.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 3. Photo Upload Zone (Android Photo Picker - zero storage permissions)
        Text("Hazard Photo Evidence *", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        if (state.intakePhotoKeyOrUri.isBlank()) {
            Surface(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(14.dp),
                color = SkySoftBg,
                border = BorderStroke(1.5.dp, SkyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .testTag("intake_photo_upload_zone")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Select civic hazard photo",
                        tint = SkyBluePrimary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Tap to Pick Photo (JPEG, PNG, WebP)", style = MaterialTheme.typography.titleSmall.copy(color = SkyBluePrimary))
                    Text("Or tap any 1-Click Scenario above · Max 8 MB", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftSlateSurface,
                border = BorderStroke(1.dp, CardBorderSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    CivicPhotoThumbnail(
                        keyOrUri = state.intakePhotoKeyOrUri,
                        contentDescription = "Selected civic hazard photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.intakePhotoLabel.ifBlank { "Selected Photo" },
                            style = MonoCodeStyle.copy(fontSize = 11.sp, color = MutedSlateInk),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.testTag("intake_photo_replace_button")
                            ) {
                                Text("Replace")
                            }
                            TextButton(
                                onClick = { viewModel.clearIntakePhoto() },
                                colors = ButtonDefaults.textButtonColors(contentColor = CriticalRose),
                                modifier = Modifier.testTag("intake_photo_remove_button")
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 4. Citizen Issue Description + Multilingual Speech-to-Text Voice Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Citizen Issue Description *", style = MaterialTheme.typography.labelLarge)
            Text(
                "${state.intakeDescription.length}/2000",
                style = MonoCodeStyle.copy(fontSize = 11.sp, color = SubtleSlateInk)
            )
        }
        Spacer(Modifier.height(6.dp))
        VoiceInputControl(
            onFinalTranscript = { viewModel.appendIntakeVoiceText(it) },
            testTagPrefix = "intake_voice"
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = state.intakeDescription,
            onValueChange = { viewModel.updateIntakeDescription(it) },
            placeholder = {
                Text("Describe the hazard in English, മലയാളം, or Manglish...")
            },
            minLines = 3,
            maxLines = 6,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("intake_description_input")
        )

        Spacer(Modifier.height(12.dp))

        // 5. Municipality / Panchayat & Ward (Optional)
        Text("Municipality / Panchayat & Ward (Optional)", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = state.intakeLocationHint,
            onValueChange = { viewModel.updateIntakeLocationHint(it) },
            placeholder = { Text("e.g., Aluva Municipality Ward 14 near Anil Bakery") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = CivicTeal) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("intake_location_input")
        )

        Spacer(Modifier.height(16.dp))

        // 6. Primary Submit Button ("Run AI Triage")
        val canSubmit = state.intakePhotoKeyOrUri.isNotBlank() && state.intakeDescription.isNotBlank() && !state.isTriaging
        Button(
            onClick = { viewModel.runCitizenAiTriage() },
            enabled = canSubmit,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CivicTeal,
                contentColor = DaylightPureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("run_ai_triage_button")
        ) {
            if (state.isTriaging) {
                CircularProgressIndicator(
                    color = DaylightPureWhite,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text("Running Gemini Multimodal Triage...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Run AI Triage", style = MaterialTheme.typography.titleSmall.copy(color = DaylightPureWhite, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun TriageResultPanel(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showRawJson by remember { mutableStateOf(false) }
    var copiedJson by remember { mutableStateOf(false) }

    LaunchedEffect(copiedJson) {
        if (copiedJson) {
            delay(2000L)
            copiedJson = false
        }
    }

    FrostedCivicCard(modifier = modifier) {
        when {
            state.isTriaging -> {
                // Loading Skeleton State
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = CivicTeal, strokeWidth = 3.dp)
                    Text("Gemini 3.8 Flash Multimodal Cross-Check", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Inspecting photo for spam guardrail, scoring visual severity (0-10), detecting Malayalam/Manglish clues, and checking ward duplicates...",
                        style = MaterialTheme.typography.bodySmall
                    )
                    LinearProgressIndicator(
                        color = SkyBluePrimary,
                        trackColor = SkySoftBg,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

            state.triageError != null -> {
                Surface(
                    color = CriticalSoftBg,
                    border = BorderStroke(1.dp, CriticalBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CriticalRose)
                            Text("AI Triage Failed", style = MaterialTheme.typography.titleMedium.copy(color = CriticalRose))
                        }
                        Text(state.triageError, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                        Button(
                            onClick = { viewModel.runCitizenAiTriage() },
                            colors = ButtonDefaults.buttonColors(containerColor = CriticalRose),
                            modifier = Modifier.testTag("triage_retry_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retry AI Triage")
                        }
                    }
                }
            }

            state.activeResultTicket == null -> {
                // Empty State: 4 numbered triage rule cards + recent tickets
                Text("K-SMART Multimodal Triage Engine", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Every citizen photo and report passes through 4 automated verification gates before LSG officer dispatch.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(12.dp))

                val rules = listOf(
                    Triple("01", "Spam Guardrail", "Rejects indoor objects (coffee mugs, selfies, screenshots) with zero officer emails."),
                    Triple("02", "Visual Cross-Check", "Scores severity strictly from photo evidence and flags exaggerated text claims."),
                    Triple("03", "6-Department Routing", "Routes to KSEB, PWD, KWA, Waste & Sanitation, Public Safety, or LSG Admin."),
                    Triple("04", "Formal K-SMART Drafting", "Translates Malayalam & Manglish into official third-person English tickets.")
                )
                rules.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (num, title, desc) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SoftSlateSurface,
                                border = BorderStroke(1.dp, CardBorderSlate),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(num, style = MonoCodeStyle.copy(color = CivicTeal, fontWeight = FontWeight.Bold))
                                    Text(title, style = MaterialTheme.typography.titleSmall)
                                    Text(desc, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                                }
                            }
                        }
                    }
                }

                if (state.tickets.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "RECENT TRIAGED TICKETS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, color = SubtleSlateInk)
                    )
                    Spacer(Modifier.height(6.dp))
                    state.tickets.take(4).forEach { ticket ->
                        Surface(
                            onClick = { viewModel.selectRecentTicketOnIntake(ticket.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = CivicSurfaceElevated,
                            border = BorderStroke(1.dp, CardBorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .testTag("recent_ticket_${ticket.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CivicPhotoThumbnail(
                                    keyOrUri = ticket.photoKeyOrUri,
                                    contentDescription = ticket.formalTitle,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(ticket.id, style = MonoCodeStyle.copy(fontSize = 11.sp, color = SkyBluePrimary))
                                        DepartmentBadge(ticket.department)
                                    }
                                    Text(
                                        ticket.formalTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                StatusPill(
                                    label = "${ticket.severityScore}/10",
                                    accent = severityColorFor(ticket.severityScore),
                                    bg = severityColorFor(ticket.severityScore).copy(alpha = 0.12f)
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val ticket = state.activeResultTicket!!

                // Top Toolbar: Segmented Toggle (K-SMART Ticket vs Raw JSON) + Copy + Download/Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftSlateSurface)
                            .padding(3.dp)
                    ) {
                        Surface(
                            onClick = { showRawJson = false },
                            shape = RoundedCornerShape(8.dp),
                            color = if (!showRawJson) CivicSurfaceElevated else Color.Transparent,
                            modifier = Modifier.testTag("toggle_ksmart_ticket")
                        ) {
                            Text(
                                "K-SMART Ticket",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (!showRawJson) DeepSlateInk else SubtleSlateInk
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            onClick = { showRawJson = true },
                            shape = RoundedCornerShape(8.dp),
                            color = if (showRawJson) CivicSurfaceElevated else Color.Transparent,
                            modifier = Modifier.testTag("toggle_raw_json")
                        ) {
                            Text(
                                "Raw JSON",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (showRawJson) DeepSlateInk else SubtleSlateInk
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(ticket.toPrettyJson()))
                                copiedJson = true
                                viewModel.showToast("Copied ${ticket.id} JSON to clipboard")
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("copy_json_button")
                        ) {
                            Icon(
                                if (copiedJson) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                                contentDescription = "Copy JSON",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (copiedJson) "Copied" else "Copy", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "${ticket.id}.json")
                                    putExtra(Intent.EXTRA_TEXT, ticket.toPrettyJson())
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export ${ticket.id}.json"))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("download_json_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = "Export JSON", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Status Banner Row
                if (!ticket.isValidCivicIssue) {
                    Surface(
                        color = CriticalSoftBg,
                        border = BorderStroke(1.dp, CriticalBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Block, contentDescription = null, tint = CriticalRose)
                            Column {
                                Text("SPAM GUARDRAIL REJECTED", style = MaterialTheme.typography.labelLarge.copy(color = CriticalRose))
                                Text(ticket.rejectionReason, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                                Text(
                                    "Officer alert email strictly suppressed (not applicable).",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val (wfColor, wfBg) = workflowStatusColors(ticket.workflowStatus)
                        StatusPill(label = ticket.id, accent = DeepSlateInk, bg = SoftSlateSurface)
                        StatusPill(label = ticket.workflowStatus.label, accent = wfColor, bg = wfBg)
                        val emailAccent = when (ticket.emailAlertStatus) {
                            EmailAlertStatus.SENT -> EmeraldGreen
                            EmailAlertStatus.SENDING -> SkyBluePrimary
                            else -> HighOrange
                        }
                        StatusPill(
                            label = ticket.emailAlertStatus.label,
                            accent = emailAccent,
                            bg = emailAccent.copy(alpha = 0.12f),
                            icon = Icons.Outlined.Email
                        )
                        if (ticket.repairVerification?.isResolved == true) {
                            StatusPill(
                                label = "AI Verified Resolved",
                                accent = EmeraldGreen,
                                bg = EmeraldSoftBg,
                                icon = Icons.Filled.Verified
                            )
                        }
                    }
                }

                if (ticket.wasCorroborationBoosted) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = HighSoftBg,
                        border = BorderStroke(1.dp, HighBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = HighOrange)
                                Text(
                                    "Linked to Active Ward Ticket — Priority Boosted!",
                                    style = MaterialTheme.typography.labelLarge.copy(color = DeepSlateInk)
                                )
                            }
                            StatusPill(
                                label = "Confirmed by ${ticket.corroborationCount} citizens",
                                accent = HighOrange,
                                bg = CivicSurfaceElevated
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (showRawJson) {
                    Surface(
                        color = StaticDarkSlate,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = ticket.toPrettyJson(),
                            style = MonoCodeStyle.copy(color = Color(0xFFA7F3D0), fontSize = 11.sp),
                            modifier = Modifier
                                .padding(14.dp)
                                .horizontalScroll(rememberScrollState())
                        )
                    }
                } else {
                    // KPI Strip: 10-Segment Severity Meter + Dept & SLA + Language/Location
                    SeverityMeterBar(score = ticket.severityScore, band = ticket.severityBand)
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = ticket.department.softBg,
                            border = BorderStroke(1.dp, ticket.department.accentColor.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("ASSIGNED DEPARTMENT", style = MaterialTheme.typography.labelSmall)
                                Text(ticket.department.fullName, style = MaterialTheme.typography.titleSmall.copy(color = ticket.department.accentColor))
                                Text("SLA: ${ticket.slaTarget}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Surface(
                            color = SoftSlateSurface,
                            border = BorderStroke(1.dp, CardBorderSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("LANGUAGE & LOCATION", style = MaterialTheme.typography.labelSmall)
                                Text("Detected: ${ticket.detectedLanguage}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    ticket.locationHint.ifBlank { "Inferred from photo/text" },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Formal Third-Person English K-SMART Summary
                    Text(ticket.formalTitle, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(ticket.formalSummary, style = MaterialTheme.typography.bodyMedium.copy(color = DeepSlateInk))

                    Spacer(Modifier.height(10.dp))

                    // Visual Severity Reasoning & Multimodal Cross-Check Callout
                    Surface(
                        color = if (ticket.exaggerationOrMismatch) HighSoftBg else EmeraldSoftBg,
                        border = BorderStroke(1.dp, if (ticket.exaggerationOrMismatch) HighBorder else EmeraldBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    if (ticket.exaggerationOrMismatch) Icons.Filled.WarningAmber else Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = if (ticket.exaggerationOrMismatch) HighOrange else EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    if (ticket.exaggerationOrMismatch) "Multimodal Cross-Check: Exaggeration / Mismatch Flagged"
                                    else "Multimodal Cross-Check: Visual & Text Aligned",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (ticket.exaggerationOrMismatch) HighOrange else EmeraldGreen
                                    )
                                )
                            }
                            Text(ticket.visualSeverityReasoning, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                            if (ticket.crossCheckNote.isNotBlank()) {
                                Text(ticket.crossCheckNote, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Recommended Field Action
                    Surface(
                        color = SkySoftBg,
                        border = BorderStroke(1.dp, SkyBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("RECOMMENDED FIELD ACTION", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                            Text(ticket.recommendedAction, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                        }
                    }

                    // Extracted Landmarks chips
                    if (ticket.landmarks.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ticket.landmarks.forEach { lm ->
                                StatusPill(label = lm, accent = CivicTeal, bg = EmeraldSoftBg, icon = Icons.Outlined.Place)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = DividerSlate)
                    Spacer(Modifier.height(12.dp))

                    // Action Footer Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ticket.isValidCivicIssue) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.updateTicketWorkflowStatus(ticket.id, WorkflowStatus.DISPATCHED) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("result_mark_dispatched_button")
                                ) {
                                    Icon(Icons.Outlined.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Mark Dispatched", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.openRepairModal(ticket.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("result_mark_resolved_button")
                                ) {
                                    Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Verify & Resolve", maxLines = 1)
                                }
                            }
                        }

                        if (ticket.shouldShowPoliceEscalation) {
                            Button(
                                onClick = { viewModel.escalateTicketToPolice(ticket) },
                                colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("escalate_to_police_button")
                            ) {
                                Icon(Icons.Filled.LocalPolice, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Escalate to Police Desk (THUNA / 112)", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = { viewModel.openQueueWithTicket(ticket.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("view_in_ticket_queue_button")
                        ) {
                            Icon(Icons.Outlined.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View in Ticket Queue")
                        }
                    }
                }
            }
        }
    }
}
