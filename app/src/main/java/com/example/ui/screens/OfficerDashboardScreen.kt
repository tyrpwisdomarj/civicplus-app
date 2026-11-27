package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState
import com.example.viewmodel.OfficerDeskTab
import kotlin.math.roundToInt

@Composable
fun OfficerDashboardScreen(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    contentPadding: PaddingValues
) {
    BackHandler { viewModel.navigateBack() }

    val scrollState = rememberScrollState()

    val validTickets = remember(state.tickets) { state.tickets.filter { it.isValidCivicIssue } }
    val openValidTickets = remember(validTickets) { validTickets.filter { it.workflowStatus != WorkflowStatus.RESOLVED } }
    val criticalSlaCount = remember(openValidTickets) { openValidTickets.count { it.severityScore >= 7 } }
    val resolvedValidCount = remember(validTickets) { validTickets.count { it.workflowStatus == WorkflowStatus.RESOLVED } }
    val resolutionRate = if (validTickets.isEmpty()) 0 else ((resolvedValidCount.toFloat() / validTickets.size) * 100f).roundToInt()
    val openPolice = remember(state.policeCases) { state.policeCases.filter { it.status != PoliceCaseStatus.DISPOSED } }
    val highCritPoliceCount = remember(openPolice) {
        openPolice.count { it.priority == PolicePriority.CRITICAL || it.priority == PolicePriority.HIGH || it.isEmergencyLifeThreat }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(contentPadding)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top 4-Card Municipal Analytics & KPI Bar
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 780.dp
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = "Total Active Hazards",
                        metric = "${openValidTickets.size}",
                        badge = "of ${validTickets.size} valid",
                        progress = if (validTickets.isEmpty()) 0f else openValidTickets.size.toFloat() / validTickets.size,
                        caption = "Open LSG civic tickets",
                        accent = SkyBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Critical SLA Alerts",
                        metric = "$criticalSlaCount",
                        badge = "Sev >= 7",
                        progress = if (openValidTickets.isEmpty()) 0f else criticalSlaCount.toFloat() / openValidTickets.size,
                        caption = "2h - 12h priority dispatch",
                        accent = CriticalRose,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Resolution Rate",
                        metric = "$resolutionRate%",
                        badge = "$resolvedValidCount closed",
                        progress = resolutionRate / 100f,
                        caption = "AI-verified & resolved",
                        accent = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Active Police Petitions",
                        metric = "${openPolice.size}",
                        badge = "$highCritPoliceCount High/Crit",
                        progress = if (openPolice.isEmpty()) 0f else highCritPoliceCount.toFloat() / openPolice.size,
                        caption = "THUNA / SHO open desk",
                        accent = PoliceIndigo,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiStatCard(
                            title = "Active Hazards",
                            metric = "${openValidTickets.size}",
                            badge = "/ ${validTickets.size}",
                            progress = if (validTickets.isEmpty()) 0f else openValidTickets.size.toFloat() / validTickets.size,
                            caption = "Open valid tickets",
                            accent = SkyBluePrimary,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            title = "Critical SLA",
                            metric = "$criticalSlaCount",
                            badge = "Sev >= 7",
                            progress = if (openValidTickets.isEmpty()) 0f else criticalSlaCount.toFloat() / openValidTickets.size,
                            caption = "Urgent SLA alerts",
                            accent = CriticalRose,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiStatCard(
                            title = "Resolution Rate",
                            metric = "$resolutionRate%",
                            badge = "$resolvedValidCount fixed",
                            progress = resolutionRate / 100f,
                            caption = "Closed tickets",
                            accent = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        KpiStatCard(
                            title = "Police Petitions",
                            metric = "${openPolice.size}",
                            badge = "$highCritPoliceCount urgent",
                            progress = if (openPolice.isEmpty()) 0f else highCritPoliceCount.toFloat() / openPolice.size,
                            caption = "Open SHO cases",
                            accent = PoliceIndigo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Desk Switcher Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftSlateSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = { viewModel.setOfficerDeskTab(OfficerDeskTab.MUNICIPAL) },
                    shape = RoundedCornerShape(9.dp),
                    color = if (state.officerDeskTab == OfficerDeskTab.MUNICIPAL) SkyBluePrimary else Color.Transparent,
                    modifier = Modifier.testTag("desk_tab_municipal")
                ) {
                    Text(
                        "Municipal LSG Queue (${state.tickets.size})",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (state.officerDeskTab == OfficerDeskTab.MUNICIPAL) DaylightPureWhite else MutedSlateInk,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
                Surface(
                    onClick = { viewModel.setOfficerDeskTab(OfficerDeskTab.SHO) },
                    shape = RoundedCornerShape(9.dp),
                    color = if (state.officerDeskTab == OfficerDeskTab.SHO) PoliceIndigo else Color.Transparent,
                    modifier = Modifier.testTag("desk_tab_sho")
                ) {
                    Text(
                        "Police SHO Desk (${openPolice.size})",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (state.officerDeskTab == OfficerDeskTab.SHO) DaylightPureWhite else MutedSlateInk,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            if (state.officerDeskTab == OfficerDeskTab.SHO) {
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.POLICE) },
                    colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("sho_file_new_petition_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Petition", fontSize = 12.sp)
                }
            }
        }

        // 3. Active Desk View
        if (state.officerDeskTab == OfficerDeskTab.MUNICIPAL) {
            MunicipalQueueSection(state = state, viewModel = viewModel)
        } else {
            PoliceShoDeskSection(state = state, viewModel = viewModel)
        }

        Spacer(Modifier.height(76.dp))
    }

    // Modal: Gemini Before/After Repair Verification
    if (state.repairModalTicket != null) {
        RepairVerificationModal(state = state, viewModel = viewModel)
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    metric: String,
    badge: String,
    progress: Float,
    caption: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    FrostedCivicCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            StatusPill(label = badge, accent = accent, bg = accent.copy(alpha = 0.12f))
        }
        Spacer(Modifier.height(6.dp))
        Text(metric, style = MonoMetricStyle.copy(fontSize = 24.sp, color = DeepSlateInk))
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = accent,
            trackColor = accent.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(5.dp))
        Text(caption, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), maxLines = 1)
    }
}

@Composable
private fun MunicipalQueueSection(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    val clipboard = LocalClipboardManager.current
    var showDeptMenu by remember { mutableStateOf(false) }
    var showInspectorJson by remember { mutableStateOf(false) }

    val filteredTickets = remember(state.tickets, state.queueSearchQuery, state.queueDepartmentFilter, state.queueStatusFilter) {
        val q = state.queueSearchQuery.trim().lowercase()
        state.tickets.filter { t ->
            val deptMatch = state.queueDepartmentFilter == null || t.department == state.queueDepartmentFilter
            val statusMatch = state.queueStatusFilter == null || t.workflowStatus == state.queueStatusFilter
            val queryMatch = q.isBlank() ||
                t.id.lowercase().contains(q) ||
                t.formalTitle.lowercase().contains(q) ||
                t.formalSummary.lowercase().contains(q) ||
                t.department.fullName.lowercase().contains(q) ||
                t.issueCategory.lowercase().contains(q) ||
                t.locationHint.lowercase().contains(q) ||
                t.citizenDescription.lowercase().contains(q) ||
                t.landmarks.any { it.lowercase().contains(q) }
            deptMatch && statusMatch && queryMatch
        }
    }

    // Filter Bar
    FrostedCivicCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.queueSearchQuery,
                onValueChange = { viewModel.setQueueSearchQuery(it) },
                placeholder = { Text("Search ID, title, ward, landmark...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("queue_search_input")
            )
            Box {
                OutlinedButton(
                    onClick = { showDeptMenu = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("queue_dept_dropdown")
                ) {
                    Text(state.queueDepartmentFilter?.shortName ?: "All Depts", maxLines = 1)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = showDeptMenu, onDismissRequest = { showDeptMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("ALL Departments") },
                        onClick = { viewModel.setQueueDepartmentFilter(null); showDeptMenu = false }
                    )
                    MunicipalDepartment.sixMunicipalDepartments.forEach { dept ->
                        DropdownMenuItem(
                            text = { Text(dept.fullName) },
                            onClick = { viewModel.setQueueDepartmentFilter(dept); showDeptMenu = false }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.queueStatusFilter == null,
                onClick = { viewModel.setQueueStatusFilter(null) },
                label = { Text("All (${state.tickets.size})") },
                modifier = Modifier.testTag("queue_status_all")
            )
            WorkflowStatus.entries.forEach { wf ->
                FilterChip(
                    selected = state.queueStatusFilter == wf,
                    onClick = { viewModel.setQueueStatusFilter(wf) },
                    label = { Text(wf.label) },
                    modifier = Modifier.testTag("queue_status_${wf.name.lowercase()}")
                )
            }
        }
    }

    // Queue Data Table / Cards
    FrostedCivicCard {
        Text("Municipal LSG Triage Queue (${filteredTickets.size})", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))

        if (filteredTickets.isEmpty()) {
            Text(
                "No civic tickets match your current filters.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredTickets.forEach { ticket ->
                    val isSelected = state.selectedQueueTicket?.id == ticket.id
                    val (wfColor, wfBg) = workflowStatusColors(ticket.workflowStatus)
                    Surface(
                        onClick = { viewModel.selectQueueTicket(ticket.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) SkySoftBg else CivicSurfaceElevated,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) SkyBluePrimary else CardBorderSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("queue_row_${ticket.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(ticket.id, style = MonoCodeStyle.copy(color = SkyBluePrimary, fontWeight = FontWeight.Bold))
                                    Text(ticket.createdAt, style = MaterialTheme.typography.labelSmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DepartmentBadge(ticket.department)
                                    StatusPill(
                                        label = "${ticket.severityScore}/10 · ${ticket.severityBand}",
                                        accent = severityColorFor(ticket.severityScore),
                                        bg = severityColorFor(ticket.severityScore).copy(alpha = 0.12f)
                                    )
                                }
                            }

                            Text(ticket.formalTitle, style = MaterialTheme.typography.titleSmall)
                            if (ticket.locationHint.isNotBlank()) {
                                Text(ticket.locationHint, style = MaterialTheme.typography.bodySmall)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(label = ticket.workflowStatus.label, accent = wfColor, bg = wfBg)
                                    if (ticket.corroborationCount > 1) {
                                        StatusPill(
                                            label = "Confirmed by ${ticket.corroborationCount} citizens",
                                            accent = HighOrange,
                                            bg = HighSoftBg
                                        )
                                    }
                                    if (ticket.repairVerification?.isResolved == true) {
                                        StatusPill(
                                            label = "AI Verified Fix",
                                            accent = EmeraldGreen,
                                            bg = EmeraldSoftBg,
                                            icon = Icons.Filled.Verified
                                        )
                                    }
                                }

                                val canVerifyFix = ticket.isValidCivicIssue && ticket.workflowStatus != WorkflowStatus.RESOLVED
                                if (canVerifyFix) {
                                    Button(
                                        onClick = { viewModel.openRepairModal(ticket.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("verify_fix_btn_${ticket.id}")
                                    ) {
                                        Text("Verify Fix & Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.selectQueueTicket(ticket.id) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Inspect", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Selected Ticket Inspector Panel
    val selected = state.selectedQueueTicket
    if (selected != null) {
        FrostedCivicCard(modifier = Modifier.testTag("ticket_inspector_panel")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("OFFICER TICKET INSPECTOR", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                    Text("${selected.id} · ${selected.formalTitle}", style = MaterialTheme.typography.titleMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { showInspectorJson = !showInspectorJson },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(if (showInspectorJson) "Card View" else "Raw JSON", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(selected.toPrettyJson()))
                            viewModel.showToast("Copied ${selected.id} JSON")
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Copy JSON", fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (showInspectorJson) {
                Surface(color = DeepSlateInk, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        selected.toPrettyJson(),
                        style = MonoCodeStyle.copy(color = Color(0xFFA7F3D0), fontSize = 11.sp),
                        modifier = Modifier
                            .padding(12.dp)
                            .horizontalScroll(rememberScrollState())
                    )
                }
            } else {
                // Before Photo & Side-by-Side After Repair Proof Card (if AI-verified)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("BEFORE PHOTO (REPORTED)", style = MaterialTheme.typography.labelSmall)
                        CivicPhotoThumbnail(
                            keyOrUri = selected.photoKeyOrUri,
                            contentDescription = "Before reported hazard photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    val proof = selected.repairVerification
                    if (proof != null && proof.isResolved) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("AFTER REPAIR PROOF (AI VERIFIED)", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen))
                            CivicPhotoThumbnail(
                                keyOrUri = proof.afterPhotoKeyOrUri,
                                contentDescription = "After repair verified photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }

                selected.repairVerification?.takeIf { it.isResolved }?.let { proof ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = EmeraldSoftBg,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("AI Verified Repair (${proof.confidenceScore}% confidence)", style = MaterialTheme.typography.labelLarge.copy(color = EmeraldGreen))
                                Text(proof.verifiedAt, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(proof.verificationNote, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                            Text(
                                "Resolution Email: [RESOLVED • AI VERIFIED] ${proof.resolutionEmailStatus.label}",
                                style = MaterialTheme.typography.labelSmall.copy(color = CivicTeal)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Original Citizen Report (${selected.detectedLanguage})", style = MaterialTheme.typography.labelMedium)
                Text(selected.citizenDescription, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))

                Spacer(Modifier.height(8.dp))
                Text("Formal K-SMART Summary", style = MaterialTheme.typography.labelMedium)
                Text(selected.formalSummary, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))

                Spacer(Modifier.height(8.dp))
                Text("Visual Verification Note", style = MaterialTheme.typography.labelMedium)
                Text("${selected.visualSeverityReasoning} ${selected.crossCheckNote}", style = MaterialTheme.typography.bodySmall)

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selected.isValidCivicIssue) {
                        OutlinedButton(onClick = { viewModel.updateTicketWorkflowStatus(selected.id, WorkflowStatus.TRIAGED) }) {
                            Text("Set Triaged")
                        }
                        OutlinedButton(onClick = { viewModel.updateTicketWorkflowStatus(selected.id, WorkflowStatus.DISPATCHED) }) {
                            Text("Mark Dispatched")
                        }
                        Button(
                            onClick = { viewModel.openRepairModal(selected.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Verify Fix & Resolve")
                        }
                    }
                    OutlinedButton(
                        onClick = { viewModel.deleteTicket(selected.id) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CriticalRose)
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete Ticket")
                    }
                }
            }
        }
    }
}

@Composable
private fun PoliceShoDeskSection(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    val filteredCases = remember(state.policeCases, state.shoSearchQuery, state.shoStatusFilter) {
        val q = state.shoSearchQuery.trim().lowercase()
        state.policeCases.filter { c ->
            val stMatch = state.shoStatusFilter == null || c.status == state.shoStatusFilter
            val qMatch = q.isBlank() ||
                c.caseRefId.lowercase().contains(q) ||
                c.districtName.lowercase().contains(q) ||
                c.stationName.lowercase().contains(q) ||
                c.caseCategory.lowercase().contains(q) ||
                c.formalSummary.lowercase().contains(q)
            stMatch && qMatch
        }
    }

    FrostedCivicCard {
        OutlinedTextField(
            value = state.shoSearchQuery,
            onValueChange = { viewModel.setShoSearchQuery(it) },
            placeholder = { Text("Search Case Ref ID, district, station, category...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sho_search_input")
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.shoStatusFilter == null,
                onClick = { viewModel.setShoStatusFilter(null) },
                label = { Text("All Cases (${state.policeCases.size})") }
            )
            PoliceCaseStatus.entries.forEach { status ->
                FilterChip(
                    selected = state.shoStatusFilter == status,
                    onClick = { viewModel.setShoStatusFilter(status) },
                    label = { Text(status.label) }
                )
            }
        }
    }

    FrostedCivicCard {
        Text("Kerala Police SHO Case Desk (${filteredCases.size})", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))

        if (filteredCases.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("No police petitions logged yet. Tap 'Load Demo' or file a new petition.", style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.POLICE) },
                    colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo)
                ) {
                    Text("Go to Police & Safety Desk")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredCases.forEach { pCase ->
                    val isSelected = state.selectedShoCase?.caseRefId == pCase.caseRefId
                    Surface(
                        onClick = { viewModel.selectShoCase(pCase.caseRefId) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) PoliceSoftBg else CivicSurfaceElevated,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) PoliceIndigo else CardBorderSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sho_case_row_${pCase.caseRefId}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pCase.caseRefId, style = MonoCodeStyle.copy(color = PoliceRoyalNavy, fontWeight = FontWeight.Bold))
                                StatusPill(label = pCase.priority.label, accent = pCase.priority.accentColor, bg = pCase.priority.softBg)
                            }
                            Text("${pCase.districtName} · ${pCase.stationName}", style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(pCase.caseCategory, style = MaterialTheme.typography.titleSmall)
                                    if (pCase.isEmergencyLifeThreat) {
                                        StatusPill("[112 EMERGENCY]", CriticalRose, CriticalSoftBg)
                                    }
                                    if (pCase.isLockedHouse) {
                                        StatusPill("[Locked House]", PoliceIndigo, PoliceSoftBg)
                                    }
                                }
                                StatusPill(pCase.status.label, SkyBluePrimary, SkySoftBg)
                            }
                        }
                    }
                }
            }
        }
    }

    // SHO Case Inspector Panel (synchronized live with Police & Safety Desk)
    val selectedCase = state.selectedShoCase
    if (selectedCase != null) {
        var remarksDraft by remember(selectedCase.caseRefId, selectedCase.disposalRemarks) {
            mutableStateOf(selectedCase.disposalRemarks)
        }
        FrostedCivicCard(modifier = Modifier.testTag("sho_case_inspector")) {
            Text("SHO LIVE CASE INSPECTOR", style = MaterialTheme.typography.labelSmall.copy(color = PoliceIndigo))
            Text("${selectedCase.caseRefId} · ${selectedCase.caseCategory}", style = MaterialTheme.typography.titleMedium)
            Text("${selectedCase.stationName} · ${selectedCase.specializedUnit}", style = MaterialTheme.typography.bodySmall)

            Spacer(Modifier.height(10.dp))
            Text("Update Live Status (Synced with Citizen Slip):", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PoliceCaseStatus.entries.forEach { st ->
                    val active = selectedCase.status == st
                    Button(
                        onClick = { viewModel.updatePoliceCaseStatus(selectedCase.caseRefId, st) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) PoliceIndigo else SoftSlateSurface,
                            contentColor = if (active) DaylightPureWhite else DeepSlateInk
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("sho_status_btn_${st.name.lowercase()}")
                    ) {
                        Text(st.label, fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("Formal Petition Summary", style = MaterialTheme.typography.labelMedium)
            Text(selectedCase.formalSummary, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))

            Spacer(Modifier.height(8.dp))
            Text("Required Documents Checklist", style = MaterialTheme.typography.labelMedium)
            selectedCase.requiredDocuments.forEach { doc ->
                Text("• $doc", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))
            Text("Actionable Legal Guidance", style = MaterialTheme.typography.labelMedium)
            Text(selectedCase.legalGuidance, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))

            Spacer(Modifier.height(12.dp))
            Text("SHO / Beat Officer Official Disposal Remarks", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = remarksDraft,
                onValueChange = { remarksDraft = it },
                placeholder = { Text("Enter beat officer deployment, inquiry findings, or disposal note...") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sho_disposal_remarks_input")
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { viewModel.savePoliceDisposalRemarks(selectedCase.caseRefId, remarksDraft) },
                colors = ButtonDefaults.buttonColors(containerColor = PoliceRoyalNavy),
                modifier = Modifier.testTag("sho_save_remarks_btn")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Disposal Remarks")
            }
        }
    }
}

@Composable
private fun RepairVerificationModal(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    val ticket = state.repairModalTicket ?: return
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setRepairAfterPhoto(uri.toString(), uri.lastPathSegment?.substringAfterLast('/') ?: "after_repair.jpg")
        }
    }

    Dialog(
        onDismissRequest = { if (!state.isAuditingRepair) viewModel.closeRepairModal() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CivicSurfaceElevated,
            border = BorderStroke(1.dp, CardBorderSlate),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .testTag("repair_verification_modal")
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GEMINI BEFORE / AFTER REPAIR AUDIT", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen))
                        Text("Verify Fix & Resolve — ${ticket.id}", style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = { if (!state.isAuditingRepair) viewModel.closeRepairModal() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close modal")
                    }
                }

                // Side-by-side Before vs After comparison
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("BEFORE (REPORTED HAZARD)", style = MaterialTheme.typography.labelSmall.copy(color = CriticalRose))
                        CivicPhotoThumbnail(
                            keyOrUri = ticket.photoKeyOrUri,
                            contentDescription = "Before hazard",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(135.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Text(ticket.formalTitle, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("AFTER REPAIR PHOTO", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen))
                        if (state.repairAfterPhotoKeyOrUri.isBlank()) {
                            Surface(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldSoftBg,
                                border = BorderStroke(1.dp, EmeraldBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(135.dp)
                                    .testTag("repair_upload_after_photo")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = EmeraldGreen)
                                    Text("Pick After Photo", style = MaterialTheme.typography.labelMedium.copy(color = EmeraldGreen))
                                }
                            }
                        } else {
                            CivicPhotoThumbnail(
                                keyOrUri = state.repairAfterPhotoKeyOrUri,
                                contentDescription = "After repair photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(135.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Text(state.repairAfterPhotoLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.loadSampleRepairedPhoto() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("load_sample_repaired_photo_btn")
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Load Sample Repaired Photo", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Text("Gallery", fontSize = 12.sp)
                    }
                }

                if (state.repairAuditRejectedNote != null) {
                    Surface(
                        color = CriticalSoftBg,
                        border = BorderStroke(1.dp, CriticalBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Audit Rejected (Ticket Kept Open): ${state.repairAuditRejectedNote}",
                            style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (state.repairAuditError != null) {
                    Surface(
                        color = CriticalSoftBg,
                        border = BorderStroke(1.dp, CriticalBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.repairAuditError,
                            style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.runGeminiRepairAudit() },
                    enabled = state.repairAfterPhotoKeyOrUri.isNotBlank() && !state.isAuditingRepair,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("run_gemini_repair_audit_btn")
                ) {
                    if (state.isAuditingRepair) {
                        CircularProgressIndicator(color = DaylightPureWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Auditing Before/After Proof with Gemini...")
                    } else {
                        Icon(Icons.Filled.Verified, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Run Gemini Repair Audit", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
