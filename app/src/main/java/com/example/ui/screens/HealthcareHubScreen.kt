package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpatialHubUiState
import com.example.viewmodel.SpatialHubViewModel

private enum class HealthTab(val label: String) {
    HOSPITALS("🏥 Hospitals & Centres"),
    DOCTORS("👨‍⚕️ Find Doctors & Specialists"),
    PRE_TRIAGE("🤖 AI Pre-Triage, Blood & 108")
}

private data class PendingBookingTarget(
    val hospitalName: String,
    val doctorName: String,
    val specialty: String,
    val isGovt: Boolean,
    val feeInr: Int,
    val slots: List<String>
)

@Composable
fun HealthcareHubScreen(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(HealthTab.HOSPITALS) }
    var bookingTarget by remember { mutableStateOf<PendingBookingTarget?>(null) }
    var pendingPrivateCheckout by remember {
        mutableStateOf<Pair<PendingBookingTarget, QuadBookingForm>?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriwinkleSectionHeader(
            breadcrumb = "Local Life Hub › Healthcare › ${activeTab.label}",
            title = "Healthcare & Wellness Hub",
            subtitle = "12 Kerala Govt & Private Hospitals, Specialist OP slots, ABHA QR e-OP Slips, AI Symptom Pre-Triage & 24x7 Blood Banks.",
            icon = Icons.Filled.LocalHospital,
            badgeText = "${hubState.appointments.size} OP Slips"
        )

        // Primary Periwinkle Sub-Section Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HealthTab.entries.forEach { tab ->
                PeriwinkleFilterChip(
                    label = tab.label,
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    testTagName = "health_tab_${tab.name.lowercase()}"
                )
            }
        }

        // Issued QR e-OP Slips Carousel (if any booked)
        if (hubState.appointments.isNotEmpty()) {
            IssuedOpSlipsSection(hubState.appointments)
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "healthTabContent"
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    HealthTab.HOSPITALS -> HospitalsDirectorySection(
                        onBookHospital = { h ->
                            bookingTarget = PendingBookingTarget(
                                hospitalName = h.name,
                                doctorName = "${h.specialties.firstOrNull() ?: "General"} Duty Medical Officer",
                                specialty = h.specialties.firstOrNull() ?: "General Medicine",
                                isGovt = h.type == "Govt",
                                feeInr = h.opFeeInr,
                                slots = listOf("08:30 AM", "10:00 AM", "11:30 AM", "03:00 PM")
                            )
                        }
                    )
                    HealthTab.DOCTORS -> DoctorsDirectorySection(
                        onBookDoctor = { doc ->
                            bookingTarget = PendingBookingTarget(
                                hospitalName = doc.hospitalName,
                                doctorName = doc.name,
                                specialty = doc.specialty,
                                isGovt = doc.isGovt,
                                feeInr = doc.feeInr,
                                slots = doc.nextAvailableSlots
                            )
                        }
                    )
                    HealthTab.PRE_TRIAGE -> SymptomPreTriageAndEmergencySection(
                        hubState = hubState,
                        hubViewModel = hubViewModel
                    )
                }
            }
        }

        Spacer(Modifier.height(84.dp))
    }

    // Instant Appointment & OP Slot Booking Dialog
    bookingTarget?.let { target ->
        OpSlotBookingDialog(
            target = target,
            activeUser = hubState.activeUser,
            onDismiss = { bookingTarget = null },
            onConfirmBooking = { form ->
                if (target.isGovt || target.feeInr <= 0) {
                    hubViewModel.bookHospitalAppointment(
                        hospitalName = target.hospitalName,
                        doctorName = target.doctorName,
                        specialty = form.specialty,
                        isGovt = true,
                        dateLabel = form.dateLabel,
                        timeSlot = form.timeSlot,
                        patientName = form.patientName,
                        patientAge = form.age,
                        abhaId = form.abhaId,
                        feePaidInr = 0,
                        utrRef = "GOVT-FREE-OP"
                    )
                    bookingTarget = null
                } else {
                    pendingPrivateCheckout = target to form
                    bookingTarget = null
                }
            }
        )
    }

    // Private Consultation UPI QR Checkout (7012692128@fam)
    pendingPrivateCheckout?.let { (target, form) ->
        UniversalUpiPaymentSheet(
            title = "OP Consultation: ${target.hospitalName}",
            subtitle = "${target.doctorName} · ${form.dateLabel} ${form.timeSlot}",
            amountInr = target.feeInr,
            referenceNote = "OP-${target.hospitalName.take(18)}",
            onDismiss = { pendingPrivateCheckout = null },
            onPaymentVerified = { utr, paid ->
                hubViewModel.bookHospitalAppointment(
                    hospitalName = target.hospitalName,
                    doctorName = target.doctorName,
                    specialty = form.specialty,
                    isGovt = false,
                    dateLabel = form.dateLabel,
                    timeSlot = form.timeSlot,
                    patientName = form.patientName,
                    patientAge = form.age,
                    abhaId = form.abhaId,
                    feePaidInr = paid,
                    utrRef = utr
                )
                pendingPrivateCheckout = null
            }
        )
    }
}

private data class QuadBookingForm(
    val dateLabel: String,
    val timeSlot: String,
    val patientName: String,
    val age: Int,
    val abhaId: String,
    val specialty: String
)

@Composable
private fun IssuedOpSlipsSection(appointments: List<HospitalAppointment>) {
    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("MY QR e-OP SLIPS (${appointments.size})", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            appointments.take(3).forEach { slip ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CivicSurfaceElevated,
                    border = BorderStroke(1.dp, if (slip.isGovt) EmeraldBorder else PeriwinkleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QrVerificationCode(
                            seedText = "${slip.slipId}|${slip.hospitalName}|${slip.patientName}|${slip.abhaId}",
                            modifier = Modifier.size(64.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(slip.slipId, style = MonoCodeStyle.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                                StatusPill(
                                    label = if (slip.isGovt) "FREE GOVT OP" else "₹${slip.feePaidInr} PAID",
                                    accent = if (slip.isGovt) EmeraldPrimary else PeriwinkleInk,
                                    bg = if (slip.isGovt) EmeraldSoftBg else PeriwinkleSoftBg
                                )
                            }
                            Text(slip.hospitalName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${slip.doctorName} · ${slip.specialty}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                            Text("${slip.dateLabel} at ${slip.timeSlot} · Patient: ${slip.patientName}", style = MaterialTheme.typography.labelSmall)
                            if (slip.abhaId.isNotBlank()) {
                                Text("ABHA ID: ${slip.abhaId}", style = MonoCodeStyle.copy(fontSize = 10.sp, color = CivicTeal))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HospitalsDirectorySection(onBookHospital: (HospitalFacility) -> Unit) {
    val context = LocalContext.current
    var typeFilter by remember { mutableStateOf("All") }
    var specialtyFilter by remember { mutableStateOf("All") }
    val specialties = listOf("All", "General Medicine", "Cardiology", "Neurology", "Oncology", "Orthopedics", "Pediatrics", "Emergency")

    val filtered = remember(typeFilter, specialtyFilter) {
        SpatialCatalog.keralaHospitals.filter { h ->
            (typeFilter == "All" || h.type == typeFilter) &&
                (specialtyFilter == "All" || h.specialties.contains(specialtyFilter))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("All", "Govt", "Private").forEach { t ->
            PeriwinkleFilterChip(
                label = if (t == "All") "All (12)" else "$t Hospitals",
                selected = typeFilter == t,
                onClick = { typeFilter = t }
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        specialties.forEach { sp ->
            PeriwinkleFilterChip(
                label = sp,
                selected = specialtyFilter == sp,
                onClick = { specialtyFilter = sp }
            )
        }
    }

    filtered.forEach { hospital ->
        var photoUrl by remember(hospital.id) { mutableStateOf<String?>(null) }
        LaunchedEffect(hospital.id) {
            photoUrl = WikimediaPhotoService.fetchThumbnailUrl(hospital.wikiQuery)
        }

        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PeriwinkleSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = hospital.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Filled.LocalHospital, contentDescription = null, tint = PeriwinkleBorder, modifier = Modifier.size(30.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = if (hospital.type == "Govt") "GOVT · FREE OP" else "PRIVATE · ₹${hospital.opFeeInr}",
                                accent = if (hospital.type == "Govt") EmeraldPrimary else PeriwinkleInk,
                                bg = if (hospital.type == "Govt") EmeraldSoftBg else PeriwinkleSoftBg
                            )
                            Text(hospital.district, style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                        }
                        Text(hospital.name, style = MaterialTheme.typography.titleMedium)
                        Text(hospital.opHours, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hospital.specialties.forEach { sp ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SoftSlateSurface,
                            border = BorderStroke(1.dp, CardBorderSlate)
                        ) {
                            Text(sp, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { openGoogleMapsQuery(context, hospital.mapQuery) },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("hospital_map_${hospital.id}")
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Maps Pin", fontSize = 12.sp)
                    }
                    ObsidianGlassCtaButton(
                        text = if (hospital.type == "Govt") "Free QR e-OP" else "Book OP (₹${hospital.opFeeInr})",
                        icon = Icons.Filled.CalendarMonth,
                        onClick = { onBookHospital(hospital) },
                        testTagName = "hospital_book_${hospital.id}",
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorsDirectorySection(onBookDoctor: (DoctorProfile) -> Unit) {
    var specialtyFilter by remember { mutableStateOf("All") }
    val specialties = listOf("All", "Cardiology", "General Medicine", "Orthopedics", "Pediatrics", "Neurology", "Oncology", "OB-GYN", "Emergency")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        specialties.forEach { sp ->
            PeriwinkleFilterChip(label = sp, selected = specialtyFilter == sp, onClick = { specialtyFilter = sp })
        }
    }

    val docs = remember(specialtyFilter) {
        SpatialCatalog.keralaDoctors.filter { specialtyFilter == "All" || it.specialty == specialtyFilter }
    }

    docs.forEach { doc ->
        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.name, style = MaterialTheme.typography.titleMedium)
                        Text("${doc.qualification} · ${doc.specialty}", style = MaterialTheme.typography.bodySmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.SemiBold))
                        Text(doc.hospitalName, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill("★ ${doc.rating}", HighOrange, HighSoftBg)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (doc.isGovt) "Govt Free" else "₹${doc.feeInr}",
                            style = MonoCodeStyle.copy(color = if (doc.isGovt) EmeraldPrimary else PeriwinkleInk, fontWeight = FontWeight.Bold)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Next Slots: ${doc.nextAvailableSlots.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk), modifier = Modifier.weight(1f))
                    ObsidianGlassCtaButton(
                        text = "Book Slot",
                        icon = Icons.Filled.Schedule,
                        onClick = { onBookDoctor(doc) },
                        testTagName = "doctor_book_${doc.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun SymptomPreTriageAndEmergencySection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    val context = LocalContext.current
    var symptoms by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("28") }

    // 1. 108 Ambulance & Karunya KASP Emergency Cards
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        LiquidGlassCard(
            modifier = Modifier.weight(1f),
            isHighlighted = false,
            onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                } catch (_: Exception) {
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusPill("24x7 EMERGENCY", CriticalRose, CriticalSoftBg)
                Text("108 KANIV Ambulance", style = MaterialTheme.typography.titleSmall)
                Text("Tap to dial Free Kerala Emergency Ambulance", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
            }
        }
        LiquidGlassCard(modifier = Modifier.weight(1f), isHighlighted = true) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusPill("KARUNYA KASP", EmeraldPrimary, EmeraldSoftBg)
                Text("₹5 Lakh Cashless", style = MaterialTheme.typography.titleSmall)
                Text("Empaneled Govt & Private Kerala Hospitals · PM-JAY", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
            }
        }
    }

    // 2. Gemini AI Symptom Pre-Triage + eSanjeevani Kerala Tele-OPD Hours
    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AI SYMPTOM PRE-TRIAGE", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                StatusPill("eSanjeevani: 8AM–8PM", CivicTeal, SkySoftBg)
            }
            Text("Describe symptoms for Gemini urgency triage, specialty routing, and eSanjeevani Kerala Tele-OPD guidance.", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Symptoms & duration") },
                placeholder = { Text("e.g., High fever 102F for 2 days with body ache and mild cough") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("health_symptom_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Age") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(90.dp)
                )
                ObsidianGlassCtaButton(
                    text = "Run Gemini Pre-Triage",
                    icon = Icons.Filled.AutoAwesome,
                    isLoading = hubState.isAnalyzingSymptoms,
                    enabled = symptoms.trim().length >= 4,
                    onClick = { hubViewModel.runSymptomPreTriage(symptoms, ageText.toIntOrNull() ?: 28) },
                    testTagName = "health_run_pretriage_btn",
                    modifier = Modifier.weight(1f)
                )
            }

            hubState.symptomError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose))
            }

            hubState.symptomResult?.let { res ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CivicSurfaceElevated,
                    border = BorderStroke(1.5.dp, PeriwinkleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(res.urgencyBand, HighOrange, HighSoftBg)
                            StatusPill(res.recommendedSpecialty, PeriwinkleInk, PeriwinkleSoftBg)
                        }
                        Text(res.summary, style = MaterialTheme.typography.bodyMedium)
                        res.immediateSteps.forEach { step ->
                            Text("• $step", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(res.eSanjeevaniAdvice, style = MaterialTheme.typography.labelSmall.copy(color = CivicTeal, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }

    // 3. 24/7 Pharmacies & Live Blood Bank Stock
    LiquidGlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("24/7 PHARMACIES & BLOOD BANK STOCK", style = MaterialTheme.typography.labelSmall.copy(color = CriticalRose, fontWeight = FontWeight.Bold))
            SpatialCatalog.bloodBanks.forEach { bank ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftSlateSurface,
                    border = BorderStroke(1.dp, CardBorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(bank.bankName, style = MaterialTheme.typography.titleSmall)
                            Text(bank.district, style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bank.unitsByGroup.forEach { (group, units) ->
                                StatusPill("$group: ${units}u", CriticalRose, CriticalSoftBg)
                            }
                        }
                        Text("24x7 Pharmacy: ${bank.pharmacy24x7} · Tel: ${bank.phone}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                }
            }
        }
    }
}

@Composable
private fun OpSlotBookingDialog(
    target: PendingBookingTarget,
    activeUser: UserAccountProfile?,
    onDismiss: () -> Unit,
    onConfirmBooking: (QuadBookingForm) -> Unit
) {
    var selectedDate by remember { mutableStateOf("Tomorrow (${SeedDataFactory.tomorrowDateIso()})") }
    var selectedSlot by remember { mutableStateOf(target.slots.firstOrNull() ?: "09:30 AM") }
    var patientName by remember { mutableStateOf(activeUser?.fullName ?: "") }
    var ageText by remember { mutableStateOf("28") }
    var abhaId by remember { mutableStateOf(activeUser?.abhaId ?: "") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CivicSurfaceElevated,
            border = BorderStroke(1.5.dp, PeriwinkleBorder),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .testTag("health_op_booking_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (target.isGovt) "FREE GOVT QR e-OP BOOKING" else "PRIVATE OP CONSULTATION",
                            style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                        )
                        Text(target.hospitalName, style = MaterialTheme.typography.titleMedium)
                        Text("${target.doctorName} · ${target.specialty}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }

                Text("Select Date", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Today", "Tomorrow (${SeedDataFactory.tomorrowDateIso()})", "In 2 Days").forEach { d ->
                        PeriwinkleFilterChip(label = d, selected = selectedDate == d, onClick = { selectedDate = d })
                    }
                }

                Text("Select OP Time Slot", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    target.slots.forEach { slot ->
                        PeriwinkleFilterChip(label = slot, selected = selectedSlot == slot, onClick = { selectedSlot = slot })
                    }
                }

                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Age") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(88.dp)
                    )
                    OutlinedTextField(
                        value = abhaId,
                        onValueChange = { abhaId = it.take(18) },
                        label = { Text("14-Digit ABHA ID (Optional)") },
                        placeholder = { Text("91-XXXX-XXXX-XXXX") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                ObsidianGlassCtaButton(
                    text = if (target.isGovt) "Issue Free QR e-OP Slip" else "Proceed to UPI QR (₹${target.feeInr})",
                    icon = if (target.isGovt) Icons.Filled.QrCode2 else Icons.Filled.Payment,
                    onClick = {
                        onConfirmBooking(
                            QuadBookingForm(
                                dateLabel = selectedDate,
                                timeSlot = selectedSlot,
                                patientName = patientName.ifBlank { activeUser?.fullName ?: "Citizen" },
                                age = ageText.toIntOrNull() ?: 28,
                                abhaId = abhaId,
                                specialty = target.specialty
                            )
                        )
                    },
                    testTagName = "health_confirm_op_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
