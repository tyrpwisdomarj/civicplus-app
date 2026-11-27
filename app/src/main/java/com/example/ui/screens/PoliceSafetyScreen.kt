package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState

@Composable
fun PoliceSafetyScreen(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    contentPadding: PaddingValues
) {
    BackHandler { viewModel.navigateBack() }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Deep Indigo-to-Sky Hero Banner with THUNA & Pol-App External Links
        Surface(
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(PoliceDeepNavy, PoliceRoyalNavy, PoliceIndigo, SkyBluePrimary)))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DaylightPureWhite.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.LocalPolice, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(26.dp))
                    }
                    Column {
                        Text(
                            "Kerala Police & Citizen Safety Desk",
                            style = MaterialTheme.typography.headlineSmall.copy(color = DaylightPureWhite)
                        )
                        Text(
                            "THUNA & Pol-App Integrated Digital e-Petition, GD & Locked House Flow",
                            style = MaterialTheme.typography.bodySmall.copy(color = DaylightPureWhite.copy(alpha = 0.88f))
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { openExternalUrl(context, "https://thuna.keralapolice.gov.in/") },
                        shape = RoundedCornerShape(10.dp),
                        color = DaylightPureWhite.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, DaylightPureWhite.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("link_thuna_portal")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Kerala Police THUNA", style = MaterialTheme.typography.labelLarge.copy(color = DaylightPureWhite))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                    Surface(
                        onClick = { openExternalUrl(context, "https://keralapolice.gov.in/") },
                        shape = RoundedCornerShape(10.dp),
                        color = DaylightPureWhite.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, DaylightPureWhite.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("link_polapp_portal")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Pol-App Portal", style = MaterialTheme.typography.labelLarge.copy(color = DaylightPureWhite))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // 2. Full Emergency Helpline Strip
        EmergencyHelplineStrip(compact = false)

        // 3. 2-Column Workspace (Wide) / Stacked (Compact)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 820.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    PoliceIntakeFormColumn(state = state, viewModel = viewModel, modifier = Modifier.weight(5f))
                    PoliceAcknowledgementColumn(state = state, viewModel = viewModel, modifier = Modifier.weight(7f))
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PoliceIntakeFormColumn(state = state, viewModel = viewModel, modifier = Modifier.fillMaxWidth())
                    PoliceAcknowledgementColumn(state = state, viewModel = viewModel, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        Spacer(Modifier.height(76.dp))
    }
}

@Composable
private fun PoliceIntakeFormColumn(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    var districtMenuExpanded by remember { mutableStateOf(false) }
    val selectedDistrict = SeedDataFactory.hubByCode(state.policeDistrictCode)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setPoliceEvidence(uri.toString(), uri.lastPathSegment?.substringAfterLast('/') ?: "evidence_photo.jpg")
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.setPoliceEvidence(uri.toString(), uri.lastPathSegment?.substringAfterLast('/') ?: "supporting_document.pdf")
        }
    }

    FrostedCivicCard(modifier = modifier) {
        Text("e-Complaint & General Diary (GD) Intake", style = MaterialTheme.typography.titleLarge)
        Text(
            "Drafted into formal Kerala Police third-person English with deterministic QR verification.",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(12.dp))

        // 1. 3 Quick Demo Scenarios
        Text("QUICK DEMO SCENARIOS", style = MaterialTheme.typography.labelSmall.copy(color = SubtleSlateInk))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SeedDataFactory.policeScenarios.forEach { sc ->
                AssistChip(
                    onClick = { viewModel.applyPoliceScenario(sc) },
                    label = { Text(sc.shortTitle, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.testTag("police_scenario_${sc.id}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Locked House Intimation Toggle (Pol-App)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (state.policeIsLockedHouse) PoliceSoftBg else SoftSlateSurface,
            border = BorderStroke(1.dp, if (state.policeIsLockedHouse) PoliceIndigo else CardBorderSlate),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.HomeWork, contentDescription = null, tint = PoliceIndigo)
                    Column {
                        Text("Locked House Intimation (Pol-App)", style = MaterialTheme.typography.labelLarge)
                        Text("Alert Janamaithri Beat Patrol while away", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Switch(
                    checked = state.policeIsLockedHouse,
                    onCheckedChange = { viewModel.setPoliceLockedHouse(it) },
                    modifier = Modifier.testTag("police_locked_house_switch")
                )
            }
        }

        if (state.policeLinkedCivicTicketId.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            StatusPill(
                label = "Escalated from LSG Ticket ${state.policeLinkedCivicTicketId}",
                accent = CriticalRose,
                bg = CriticalSoftBg,
                icon = Icons.Filled.Link
            )
        }

        Spacer(Modifier.height(12.dp))

        // 2. Kerala District Selector (All 14 Districts TVM..KSD)
        Text("Kerala Police District (14 Districts) *", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { districtMenuExpanded = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("police_district_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${selectedDistrict.code} — ${selectedDistrict.name}", color = DeepSlateInk)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = DeepSlateInk)
                }
            }
            DropdownMenu(
                expanded = districtMenuExpanded,
                onDismissRequest = { districtMenuExpanded = false },
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                SeedDataFactory.keralaDistricts.forEach { dist ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text("${dist.code} — ${dist.name}", fontWeight = FontWeight.SemiBold)
                                Text(dist.defaultPoliceStation, style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        onClick = {
                            viewModel.setPoliceDistrict(dist.code)
                            districtMenuExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Default Station: ${selectedDistrict.defaultPoliceStation} · Patrol: ${selectedDistrict.highwayPatrolDesk}",
            style = MaterialTheme.typography.bodySmall.copy(color = PoliceIndigo)
        )

        Spacer(Modifier.height(12.dp))

        // 3. Incident Date & Time
        Text("Incident Date & Time", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = state.policeIncidentDateTime,
            onValueChange = { viewModel.setPoliceDateTime(it) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null, tint = PoliceIndigo) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("police_datetime_input")
        )

        Spacer(Modifier.height(12.dp))

        // 4. Multilingual Incident Statement + Voice Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Multilingual Incident Statement *", style = MaterialTheme.typography.labelLarge)
            Text("${state.policeStatement.length}/2500", style = MonoCodeStyle.copy(fontSize = 11.sp))
        }
        Spacer(Modifier.height(6.dp))
        VoiceInputControl(
            onFinalTranscript = { viewModel.appendPoliceVoiceText(it) },
            testTagPrefix = "police_voice"
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = state.policeStatement,
            onValueChange = { viewModel.setPoliceStatement(it) },
            placeholder = { Text("Enter incident details in English, Malayalam, or Manglish (min 8 chars)...") },
            minLines = 4,
            maxLines = 7,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("police_statement_input")
        )

        Spacer(Modifier.height(12.dp))

        // 5. Supporting Evidence Upload (Optional Photo or PDF)
        Text("Supporting Evidence (Optional Photo / PDF)", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        if (state.policeEvidenceKeyOrUri.isBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("police_upload_photo_btn")
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Attach Photo")
                }
                OutlinedButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("police_upload_pdf_btn")
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Attach PDF")
                }
            }
        } else {
            Surface(
                color = SoftSlateSurface,
                border = BorderStroke(1.dp, CardBorderSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.policeEvidenceLabel.ifBlank { state.policeEvidenceKeyOrUri },
                        style = MonoCodeStyle.copy(fontSize = 11.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { viewModel.clearPoliceEvidence() },
                        colors = ButtonDefaults.textButtonColors(contentColor = CriticalRose)
                    ) {
                        Text("Remove")
                    }
                }
            }
        }

        if (state.policeError != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = CriticalSoftBg,
                border = BorderStroke(1.dp, CriticalBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.policeError, style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose), modifier = Modifier.padding(10.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        // 6. Submit Button
        Button(
            onClick = { viewModel.submitPoliceComplaint() },
            enabled = state.policeStatement.trim().length >= 8 && !state.isSubmittingPolice,
            colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_police_complaint_btn")
        ) {
            if (state.isSubmittingPolice) {
                CircularProgressIndicator(color = DaylightPureWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Analyzing Petition & Generating QR Slip...")
            } else {
                Icon(Icons.Filled.QrCode2, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Submit Police e-Complaint & Issue QR Slip", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PoliceAcknowledgementColumn(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeCase = state.activePoliceCase

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (activeCase == null) {
            FrostedCivicCard {
                Text("Digital Police Petition Acknowledgement Slip", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Submit a complaint on the left or tap 'Load Demo' in the top bar to preview an official THUNA / Pol-App acknowledgement slip with deterministic 21x21 QR verification and live 4-step SHO status tracking.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            // 1. Conditional Immediate Crimson DIAL 112 NOW Banner
            if (activeCase.isEmergencyLifeThreat) {
                Surface(
                    onClick = { dialHelpline(context, "112") },
                    color = CriticalRose,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dial_112_emergency_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(28.dp))
                            Column {
                                Text(
                                    "LIFE-SAFETY EMERGENCY — DIAL 112 NOW",
                                    style = MaterialTheme.typography.titleSmall.copy(color = DaylightPureWhite, fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    "Immediate Kerala Police ERSS 112 voice dispatch recommended.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = DaylightPureWhite.copy(alpha = 0.92f))
                                )
                            }
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = DaylightPureWhite) {
                            Text(
                                "CALL 112",
                                style = MonoCodeStyle.copy(color = CriticalRose, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 2. Digital Police Petition Acknowledgement Slip
            FrostedCivicCard(contentPadding = PaddingValues(0.dp)) {
                // Dark Navy Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        .background(Brush.horizontalGradient(listOf(PoliceDeepNavy, PoliceRoyalNavy)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "KERALA POLICE ACKNOWLEDGEMENT SLIP",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF93C5FD), letterSpacing = 0.8.sp)
                            )
                            Text(
                                activeCase.caseRefId,
                                style = MonoMetricStyle.copy(color = DaylightPureWhite, fontSize = 19.sp)
                            )
                        }
                        StatusPill(
                            label = activeCase.priority.label,
                            accent = activeCase.priority.accentColor,
                            bg = DaylightPureWhite
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${activeCase.caseRefId}_receipt.txt")
                                    putExtra(Intent.EXTRA_TEXT, activeCase.toReceiptText())
                                }
                                context.startActivity(Intent.createChooser(intent, "Download / Share Petition Slip"))
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DaylightPureWhite),
                            border = BorderStroke(1.dp, DaylightPureWhite.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("download_police_slip_btn")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Download Slip (.txt)", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Print Petition ${activeCase.caseRefId}")
                                    putExtra(Intent.EXTRA_TEXT, activeCase.toReceiptText())
                                }
                                context.startActivity(Intent.createChooser(intent, "Print / Share Slip"))
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DaylightPureWhite),
                            border = BorderStroke(1.dp, DaylightPureWhite.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("print_police_slip_btn")
                        ) {
                            Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Print", fontSize = 12.sp)
                        }
                    }
                }

                // Body with Deterministic 21x21 QR Verification Matrix
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            SlipMetaRow("Jurisdictional Station", activeCase.stationName)
                            SlipMetaRow("Specialized Unit", activeCase.specializedUnit)
                            SlipMetaRow("Case Category", activeCase.caseCategory)
                            SlipMetaRow("Incident Date/Time", activeCase.incidentDateTime)
                            if (activeCase.shoEmailAlertStatus != EmailAlertStatus.NOT_APPLICABLE) {
                                StatusPill(
                                    label = "SHO Alert: ${activeCase.shoEmailAlertStatus.label}",
                                    accent = EmeraldGreen,
                                    bg = EmeraldSoftBg,
                                    icon = Icons.Outlined.MarkEmailRead
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            QrVerificationCode(
                                seedText = activeCase.caseRefId,
                                modifier = Modifier
                                    .size(104.dp)
                                    .testTag("police_qr_matrix")
                            )
                            Text("21x21 QR Verify", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // 4-Step Live Status Progress Bar (Synced with Officer SHO Desk)
                    Surface(
                        color = PoliceSoftBg,
                        border = BorderStroke(1.dp, PoliceBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("LIVE PETITION STATUS TRACKER", style = MaterialTheme.typography.labelSmall.copy(color = PoliceIndigo))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PoliceCaseStatus.entries.forEach { step ->
                                    val reached = activeCase.status.stepIndex >= step.stepIndex
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (reached) PoliceIndigo else DividerSlate),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${step.stepIndex + 1}",
                                                style = MonoCodeStyle.copy(
                                                    fontSize = 10.sp,
                                                    color = if (reached) DaylightPureWhite else SubtleSlateInk
                                                )
                                            )
                                        }
                                        Text(
                                            text = when (step) {
                                                PoliceCaseStatus.SUBMITTED -> "Submitted"
                                                PoliceCaseStatus.ASSIGNED -> "SHO / Beat"
                                                PoliceCaseStatus.UNDER_INQUIRY -> "Inquiry"
                                                PoliceCaseStatus.DISPOSED -> "Disposed"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                color = if (reached) PoliceRoyalNavy else SubtleSlateInk
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Formal Petition Summary
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("FORMAL THIRD-PERSON e-PETITION SUMMARY", style = MaterialTheme.typography.labelSmall)
                        Text(activeCase.formalSummary, style = MaterialTheme.typography.bodyMedium.copy(color = DeepSlateInk))
                    }

                    // Required Documents Checklist
                    Surface(
                        color = SoftSlateSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("REQUIRED DOCUMENTS CHECKLIST", style = MaterialTheme.typography.labelSmall)
                            activeCase.requiredDocuments.forEach { doc ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, tint = CivicTeal, modifier = Modifier.size(15.dp))
                                    Text(doc, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                                }
                            }
                        }
                    }

                    // Actionable Legal & Procedural Guidance
                    Surface(
                        color = SkySoftBg,
                        border = BorderStroke(1.dp, SkyBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("ACTIONABLE LEGAL & PROCEDURAL GUIDANCE", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                            Text(activeCase.legalGuidance, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                        }
                    }

                    if (activeCase.disposalRemarks.isNotBlank()) {
                        Surface(
                            color = EmeraldSoftBg,
                            border = BorderStroke(1.dp, EmeraldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("SHO / BEAT OFFICER DISPOSAL REMARKS", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen))
                                Text(activeCase.disposalRemarks, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                            }
                        }
                    }
                }
            }
        }

        // 3. Your Logged Petitions & GD Entries
        if (state.policeCases.isNotEmpty()) {
            FrostedCivicCard {
                Text("Your Logged Petitions & GD Entries (${state.policeCases.size})", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.policeCases.forEach { item ->
                        val selected = state.activePoliceCase?.caseRefId == item.caseRefId
                        Surface(
                            onClick = { viewModel.selectActivePoliceCase(item.caseRefId) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) PoliceSoftBg else CivicSurfaceElevated,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) PoliceIndigo else CardBorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("logged_petition_${item.caseRefId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.caseRefId, style = MonoCodeStyle.copy(color = PoliceRoyalNavy, fontWeight = FontWeight.Bold))
                                    Text(item.caseCategory, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.districtName} · ${item.stationName}", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                }
                                StatusPill(item.status.label, PoliceIndigo, PoliceSoftBg)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlipMetaRow(label: String, value: String) {
    Column {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
        Text(value, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk, fontWeight = FontWeight.SemiBold))
    }
}
