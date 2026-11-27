package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MunicipalDepartment
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState

@Composable
fun RoutingPolicyScreen(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    contentPadding: PaddingValues
) {
    BackHandler { viewModel.navigateBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        Surface(
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(HighAmber, HighOrange, CriticalRose)))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "K-SMART & Kerala LSG Routing Policy Standard",
                    style = MaterialTheme.typography.headlineSmall.copy(color = DaylightPureWhite)
                )
                Text(
                    "Deterministic multimodal guardrails, 6-department SLA routing matrix, duplicate corroboration escalation, and Kerala Police THUNA / 112 ERSS handoff rules.",
                    style = MaterialTheme.typography.bodySmall.copy(color = DaylightPureWhite.copy(alpha = 0.94f))
                )
            }
        }

        // 6-Department Routing Matrix
        FrostedCivicCard {
            Text("6-Department Kerala Municipal Routing Matrix", style = MaterialTheme.typography.titleLarge)
            Text(
                "Tap any department to inspect its live filtered queue in the Officer Dashboard.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MunicipalDepartment.sixMunicipalDepartments.forEach { dept ->
                    val count = state.tickets.count { it.department == dept }
                    Surface(
                        onClick = { viewModel.filterQueueByDepartmentFromSidebar(dept) },
                        shape = RoundedCornerShape(14.dp),
                        color = dept.softBg,
                        border = BorderStroke(1.dp, dept.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("policy_dept_${dept.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(dept.fullName, style = MaterialTheme.typography.titleSmall.copy(color = dept.accentColor))
                                Text("SLA Target: ${dept.slaTarget} · Helpline: ${dept.helpline}", style = MonoCodeStyle.copy(fontSize = 11.sp, color = MutedSlateInk))
                            }
                            StatusPill(
                                label = "$count tickets ->",
                                accent = dept.accentColor,
                                bg = CivicSurfaceElevated
                            )
                        }
                    }
                }
            }
        }

        // Multimodal Guardrails & Clustering Rules
        FrostedCivicCard {
            Text("Automated AI Triage & Escalation Rules", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))

            val policyRules = listOf(
                Triple(
                    "Spam Guardrail (Zero-Email Suppression)",
                    "Any non-civic indoor photo (e.g., coffee mug, selfie, desk, screenshot) is rejected with Severity 0/10, status = Rejected, and emailAlertStatus = not_applicable.",
                    CriticalRose
                ),
                Triple(
                    "Multimodal Visual Cross-Check",
                    "Severity (1-10) is anchored strictly on photo evidence. If citizen text exaggerates a minor curb puddle as a catastrophic flood, exaggeration_or_mismatch = true and score is downgraded to 1-3.",
                    SkyBluePrimary
                ),
                Triple(
                    "Duplicate Report Clustering (+1 Priority Boost)",
                    "Open tickets in the same municipal department with overlapping ward/landmark tokens (score >= 2) merge automatically: corroborationCount increments (+1), severity boosts +1 (capped at 10), and SLA tightens.",
                    HighOrange
                ),
                Triple(
                    "Kerala Police THUNA & 112 ERSS Escalation",
                    "Any ticket with requires_police_escalation = true, department = Public Safety & Encroachment, or severity_score >= 8 activates 1-click escalation to Police & Safety Desk with auto-detected Kerala district.",
                    PoliceIndigo
                ),
                Triple(
                    "Gemini Before / After Repair Verification",
                    "Officers close tickets only after uploading After-Repair visual proof audited by Gemini 3.8 Flash. Failed audits keep tickets open; passing audits mark AI Verified Resolved and trigger closure alerts.",
                    EmeraldGreen
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                policyRules.forEach { (title, desc, color) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = color.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, color.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = color))
                            Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                        }
                    }
                }
            }
        }

        // Severity Band Legend
        FrostedCivicCard {
            Text("Visual Severity Band Reference (0 - 10)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            SeverityMeterBar(score = 10, band = "Scale 1-10")
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill("9-10 Critical", CriticalRose, CriticalSoftBg, modifier = Modifier.weight(1f))
                StatusPill("7-8 High", HighOrange, HighSoftBg, modifier = Modifier.weight(1f))
                StatusPill("4-6 Medium", SkyBluePrimary, SkySoftBg, modifier = Modifier.weight(1f))
                StatusPill("1-3 Low", EmeraldPrimary, EmeraldSoftBg, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(76.dp))
    }
}
