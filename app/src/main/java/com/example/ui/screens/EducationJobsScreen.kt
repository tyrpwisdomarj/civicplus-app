package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpatialCatalog
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpatialHubUiState
import com.example.viewmodel.SpatialHubViewModel

private enum class EduJobTab(val label: String) {
    STUDY_PLAN("📚 AI Study Plan"),
    ADMISSIONS("🎓 Admissions & SOP"),
    JOBS("💼 Jobs & Careers")
}

@Composable
fun EducationJobsScreen(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(EduJobTab.STUDY_PLAN) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriwinkleSectionHeader(
            breadcrumb = "Local Life Hub › Education & Jobs › ${activeTab.label}",
            title = "Education, Admissions & Careers",
            subtitle = "Gemini AI Study Plan Generator, 1-Click Admission & SOP Autofill, and Kerala PSC / DWMS / Technopark / Student Gig Portal.",
            icon = Icons.Filled.School,
            badgeText = "${hubState.jobApplications.size} Applied"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EduJobTab.entries.forEach { tab ->
                PeriwinkleFilterChip(
                    label = tab.label,
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    testTagName = "edu_tab_${tab.name.lowercase()}"
                )
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "eduTabContent"
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    EduJobTab.STUDY_PLAN -> StudyPlanSection(hubState, hubViewModel)
                    EduJobTab.ADMISSIONS -> AdmissionsSopSection(hubState, hubViewModel)
                    EduJobTab.JOBS -> JobsPortalSection(hubState, hubViewModel)
                }
            }
        }

        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun StudyPlanSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    var examTitle by remember { mutableStateOf("Kerala PSC LSG AE / Degree Level") }
    var dailyHoursText by remember { mutableStateOf("4") }
    var focusTopics by remember { mutableStateOf("Kerala Renaissance, Quantitative Aptitude, K-SMART Governance") }

    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("GEMINI AI STUDY PLAN GENERATOR", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Kerala PSC LSG AE", "KEAM Engineering", "GATE CS 2027", "UPSC Prelims", "KTU B.Tech Finals").forEach { preset ->
                    PeriwinkleFilterChip(
                        label = preset,
                        selected = examTitle.startsWith(preset),
                        onClick = { examTitle = preset }
                    )
                }
            }
            OutlinedTextField(
                value = examTitle,
                onValueChange = { examTitle = it },
                label = { Text("Target Exam or Course") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("study_exam_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dailyHoursText,
                    onValueChange = { dailyHoursText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Hrs / Day") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(100.dp)
                )
                OutlinedTextField(
                    value = focusTopics,
                    onValueChange = { focusTopics = it },
                    label = { Text("Weak / Focus Areas") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            ObsidianGlassCtaButton(
                text = "Generate Checkable AI Study Plan",
                icon = Icons.Filled.AutoAwesome,
                isLoading = hubState.isGeneratingStudyPlan,
                enabled = examTitle.isNotBlank(),
                onClick = {
                    hubViewModel.generateStudyPlan(
                        examTitle = examTitle,
                        dailyHours = dailyHoursText.toIntOrNull() ?: 4,
                        focusTopics = focusTopics
                    )
                },
                testTagName = "study_generate_btn",
                modifier = Modifier.fillMaxWidth()
            )

            hubState.studyPlanError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose))
            }
        }
    }

    hubState.studyPlans.forEach { plan ->
        val done = plan.tasks.count { it.completed }
        val total = plan.tasks.size.coerceAtLeast(1)
        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.examTitle, style = MaterialTheme.typography.titleMedium)
                        Text("${plan.dailyHours} hrs/day · Created ${plan.createdAt}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                    StatusPill("$done/$total Done", EmeraldPrimary, EmeraldSoftBg)
                }
                Text(plan.summary, style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(
                    progress = { done.toFloat() / total },
                    color = PeriwinkleBorder,
                    trackColor = SoftSlateSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                )
                plan.tasks.forEach { task ->
                    Surface(
                        onClick = { hubViewModel.toggleStudyTask(plan.id, task.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (task.completed) EmeraldSoftBg else SoftSlateSurface,
                        border = BorderStroke(1.dp, if (task.completed) EmeraldBorder else CardBorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(checked = task.completed, onCheckedChange = { hubViewModel.toggleStudyTask(plan.id, task.id) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${task.dayLabel} · ${task.timeBlock}", style = MonoCodeStyle.copy(fontSize = 10.sp, color = PeriwinkleInk))
                                Text(
                                    text = task.topic,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdmissionsSopSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("1-CLICK ADMISSION & AI SOP AUTOFILL", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Text(
                "Profile Auto-Fill: ${hubState.activeUser?.fullName ?: "Student"} · ${hubState.activeUser?.academicTrack ?: "B.Tech CS"} · ${hubState.activeUser?.homeDistrict ?: "Pathanamthitta"}",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk)
            )
            if (hubState.isGeneratingSop) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = PeriwinkleBorder, modifier = Modifier.size(18.dp))
                    Text("Drafting tailored Gemini Statement of Purpose & submitting...", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }

    SpatialCatalog.universityPrograms.forEach { prog ->
        val alreadyApplied = hubState.admissions.firstOrNull { it.institution == prog.institution && it.programName == prog.programName }
        LiquidGlassCard(isHighlighted = alreadyApplied != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prog.institution, style = MaterialTheme.typography.titleMedium)
                        Text(prog.programName, style = MaterialTheme.typography.bodySmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.SemiBold))
                        Text("${prog.location} · Deadline: ${prog.deadline} · App Fee ₹${prog.feeInr}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                }

                if (alreadyApplied != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSoftBg,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("✓ ${alreadyApplied.status} (${alreadyApplied.id})", style = MaterialTheme.typography.labelMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold))
                            Text(alreadyApplied.sopText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    ObsidianGlassCtaButton(
                        text = "1-Click AI SOP & Autofill Apply",
                        icon = Icons.Filled.AutoAwesome,
                        enabled = !hubState.isGeneratingSop,
                        onClick = { hubViewModel.generateAndSubmitAdmission(prog) },
                        testTagName = "admission_apply_${prog.id}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun JobsPortalSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    var categoryFilter by remember { mutableStateOf("All") }
    val categories = listOf("All", "Kerala PSC", "DWMS / KKEM", "Technopark / Infopark", "Student Gigs")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        categories.forEach { cat ->
            PeriwinkleFilterChip(
                label = cat,
                selected = categoryFilter == cat,
                onClick = { categoryFilter = cat }
            )
        }
    }

    val jobs = remember(categoryFilter) {
        SpatialCatalog.jobListings.filter { categoryFilter == "All" || it.category == categoryFilter }
    }

    jobs.forEach { job ->
        val applied = hubState.jobApplications.any { it.jobId == job.id }
        LiquidGlassCard(isHighlighted = applied) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(job.category, PeriwinkleInk, PeriwinkleSoftBg)
                    Text(job.compensation, style = MonoCodeStyle.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp))
                }
                Text(job.title, style = MaterialTheme.typography.titleMedium)
                Text("${job.organization} · ${job.location}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    job.skills.forEach { sk ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SoftSlateSurface,
                            border = BorderStroke(1.dp, CardBorderSlate)
                        ) {
                            Text(sk, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }

                if (applied) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldSoftBg,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Smart Profile Submitted ✓", style = MaterialTheme.typography.labelLarge.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                } else {
                    ObsidianGlassCtaButton(
                        text = "1-Click Smart Profile Apply",
                        icon = Icons.Filled.WorkOutline,
                        onClick = { hubViewModel.applyToJobWithProfile(job) },
                        testTagName = "job_apply_${job.id}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
