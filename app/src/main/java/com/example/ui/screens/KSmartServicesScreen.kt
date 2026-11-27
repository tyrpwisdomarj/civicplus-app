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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpatialHubUiState
import com.example.viewmodel.SpatialHubViewModel

private enum class KSmartTab(val label: String) {
    CERTIFICATES("Certificates & Trade"),
    PETITIONS("Mass Petitions"),
    DIGILOCKER_PAY("DigiLocker & Tax Pay")
}

@Composable
fun KSmartServicesScreen(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(KSmartTab.CERTIFICATES) }
    var pendingBillPay by remember { mutableStateOf<Triple<String, String, Int>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriwinkleSectionHeader(
            breadcrumb = "Civic & Governance › K-SMART › ${activeTab.label}",
            title = "K-SMART & Public Services",
            subtitle = "Municipal certificates, ward mass petitions, DigiLocker readiness, and LSG / KSEB / KWA UPI utility quick-pay.",
            icon = Icons.Filled.AccountBalance,
            badgeText = "${hubState.ksmartRequests.size} Filed"
        )

        // Sub-Section Periwinkle Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PeriwinkleFilterChip(
                label = "Certificates & Trade",
                selected = activeTab == KSmartTab.CERTIFICATES,
                onClick = { activeTab = KSmartTab.CERTIFICATES },
                icon = Icons.Filled.Description,
                badge = hubState.ksmartRequests.size.takeIf { it > 0 }?.toString(),
                testTagName = "ksmart_tab_certificates"
            )
            PeriwinkleFilterChip(
                label = "Mass Petitions",
                selected = activeTab == KSmartTab.PETITIONS,
                onClick = { activeTab = KSmartTab.PETITIONS },
                icon = Icons.Filled.Campaign,
                badge = "${hubState.petitions.size}",
                testTagName = "ksmart_tab_petitions"
            )
            PeriwinkleFilterChip(
                label = "DigiLocker & Tax Pay",
                selected = activeTab == KSmartTab.DIGILOCKER_PAY,
                onClick = { activeTab = KSmartTab.DIGILOCKER_PAY },
                icon = Icons.Filled.VerifiedUser,
                testTagName = "ksmart_tab_digilocker"
            )
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ksmartTabTransition"
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    KSmartTab.CERTIFICATES -> KSmartCertificatesSection(hubState, hubViewModel)
                    KSmartTab.PETITIONS -> KSmartPetitionsSection(hubState, hubViewModel)
                    KSmartTab.DIGILOCKER_PAY -> KSmartDigiLockerAndPaySection(
                        hubState = hubState,
                        hubViewModel = hubViewModel,
                        onLaunchUpiPay = { biller, consumerNo, amount ->
                            pendingBillPay = Triple(biller, consumerNo, amount)
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(84.dp))
    }

    pendingBillPay?.let { (biller, consumerNo, amount) ->
        UniversalUpiPaymentSheet(
            title = "$biller Quick-Pay",
            subtitle = "Consumer / Assessment ID: $consumerNo",
            amountInr = amount,
            referenceNote = "$biller-$consumerNo",
            onDismiss = { pendingBillPay = null },
            onPaymentVerified = { utr, paid ->
                hubViewModel.recordUtilityBillPayment(biller, consumerNo, paid, utr)
                pendingBillPay = null
            }
        )
    }
}

@Composable
private fun KSmartCertificatesSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    val serviceOptions = listOf(
        "Birth / Death / Marriage Certificate",
        "Trade License (D&O) Renewal",
        "Building Permit & Occupancy",
        "Ownership / Property Assessment",
        "Residency & Possession Certificate"
    )
    var selectedService by remember { mutableStateOf(serviceOptions.first()) }
    var wardInput by remember(hubState.activeUser?.homeDistrict) {
        mutableStateOf(hubState.activeUser?.homeDistrict ?: "Pathanamthitta, Kerala")
    }
    var detailsInput by remember { mutableStateOf("") }

    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "FILE DIGITAL K-SMART APPLICATION",
                style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
            )
            Text(
                "Applicant: ${hubState.activeUser?.fullName ?: "Citizen"} (Auto-filled from isolated vault)",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                serviceOptions.forEach { svc ->
                    PeriwinkleFilterChip(
                        label = svc.substringBefore(" (").take(24),
                        selected = selectedService == svc,
                        onClick = { selectedService = svc }
                    )
                }
            }

            OutlinedTextField(
                value = wardInput,
                onValueChange = { wardInput = it },
                label = { Text("Ward / Municipality / Grama Panchayat") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = detailsInput,
                onValueChange = { detailsInput = it },
                label = { Text("Application Notes / Building or Shop Ref") },
                placeholder = { Text("e.g., Ward 14 shop D&O renewal for FY 2026-27") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            ObsidianGlassCtaButton(
                text = "Submit K-SMART Request",
                icon = Icons.Filled.Send,
                onClick = {
                    hubViewModel.submitKSmartCertificate(selectedService, wardInput, detailsInput)
                    detailsInput = ""
                },
                testTagName = "ksmart_submit_cert_btn",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    LiquidGlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("My K-SMART Applications (${hubState.ksmartRequests.size})", style = MaterialTheme.typography.titleMedium)
            if (hubState.ksmartRequests.isEmpty()) {
                Text(
                    "No applications filed yet under this profile. Submit a certificate or trade license request above.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk)
                )
            } else {
                hubState.ksmartRequests.forEach { req ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftSlateSurface,
                        border = BorderStroke(1.dp, CardBorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(req.id, style = MonoCodeStyle.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                                StatusPill(req.status, EmeraldPrimary, EmeraldSoftBg)
                            }
                            Text(req.serviceType, style = MaterialTheme.typography.titleSmall)
                            Text("${req.wardOrDistrict} · ${req.createdAt}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                            Text(req.details, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KSmartPetitionsSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var petTitle by remember { mutableStateOf("") }
    var petWard by remember(hubState.activeUser?.homeDistrict) {
        mutableStateOf(hubState.activeUser?.homeDistrict ?: "Pathanamthitta Ward 14")
    }
    var petCategory by remember { mutableStateOf("KSEB / Streetlight") }
    var petDesc by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Neighborhood Mass Petitions", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(
            onClick = { showCreateForm = !showCreateForm },
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.testTag("ksmart_new_petition_toggle")
        ) {
            Icon(if (showCreateForm) Icons.Filled.Close else Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (showCreateForm) "Close" else "New Petition", fontSize = 12.sp)
        }
    }

    if (showCreateForm) {
        LiquidGlassCard(isHighlighted = true) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("START A WARD MASS PETITION", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                OutlinedTextField(
                    value = petTitle,
                    onValueChange = { petTitle = it },
                    label = { Text("Petition Headline") },
                    placeholder = { Text("e.g., Pedestrian Zebra Crossing near Govt School") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = petWard,
                    onValueChange = { petWard = it },
                    label = { Text("Ward / Locality") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = petDesc,
                    onValueChange = { petDesc = it },
                    label = { Text("Community Impact Details") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ObsidianGlassCtaButton(
                    text = "Publish Ward Petition",
                    icon = Icons.Filled.Campaign,
                    enabled = petTitle.trim().length >= 5,
                    onClick = {
                        hubViewModel.createPetition(petTitle, petWard, petCategory, petDesc)
                        petTitle = ""
                        petDesc = ""
                        showCreateForm = false
                    },
                    testTagName = "ksmart_publish_petition_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    hubState.petitions.forEach { pet ->
        val progress = (pet.coSignCount.toFloat() / pet.targetQuorum.coerceAtLeast(1)).coerceIn(0f, 1f)
        LiquidGlassCard(isHighlighted = pet.signedByCurrentUser) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(pet.category, PeriwinkleInk, PeriwinkleSoftBg)
                    Text(pet.ward, style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                }
                Text(pet.title, style = MaterialTheme.typography.titleMedium)
                Text(pet.description, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                LinearProgressIndicator(
                    progress = { progress },
                    color = PeriwinkleBorder,
                    trackColor = SoftSlateSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${pet.coSignCount} / ${pet.targetQuorum} Co-Signers",
                        style = MonoCodeStyle.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                    )
                    Button(
                        onClick = { hubViewModel.toggleCoSignPetition(pet.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pet.signedByCurrentUser) EmeraldPrimary else ObsidianCtaContainer,
                            contentColor = DaylightPureWhite
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("petition_cosign_${pet.id}")
                    ) {
                        Icon(
                            if (pet.signedByCurrentUser) Icons.Filled.CheckCircle else Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(if (pet.signedByCurrentUser) "Co-Signed ✓" else "Co-Sign Petition", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun KSmartDigiLockerAndPaySection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    onLaunchUpiPay: (biller: String, consumerNo: String, amountInr: Int) -> Unit
) {
    val readyCount = hubState.digiLockerItems.count { it.ready }
    val totalCount = hubState.digiLockerItems.size.coerceAtLeast(1)

    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DIGILOCKER READINESS CHECKLIST", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                    Text("Instant K-SMART & Subsidy Document Vault", style = MaterialTheme.typography.titleMedium)
                }
                StatusPill("$readyCount/$totalCount Ready", EmeraldPrimary, EmeraldSoftBg)
            }

            LinearProgressIndicator(
                progress = { readyCount.toFloat() / totalCount },
                color = EmeraldPrimary,
                trackColor = SoftSlateSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            hubState.digiLockerItems.forEach { item ->
                Surface(
                    onClick = { hubViewModel.toggleDigiLockerItem(item.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (item.ready) EmeraldSoftBg else SoftSlateSurface,
                    border = BorderStroke(1.dp, if (item.ready) EmeraldBorder else CardBorderSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("digilocker_item_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(checked = item.ready, onCheckedChange = { hubViewModel.toggleDigiLockerItem(item.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                            Text(item.issuer, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                        }
                        if (item.ready) {
                            Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    // Utility Quick-Pay via 7012692128@fam UPI QR
    var selectedBiller by remember { mutableStateOf("LSG Property Tax") }
    var consumerNo by remember { mutableStateOf("PTA-W14-88210") }
    var billAmountText by remember { mutableStateOf("1240") }

    LiquidGlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("LSG / KSEB / KWA UTILITY QUICK-PAY", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Text("Pay municipal & utility bills via 7012692128@fam UPI QR and auto-log to Expenses.", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple("LSG Property Tax", "PTA-W14-88210", "1450"),
                    Triple("KSEB Electricity", "1156482901234", "1240"),
                    Triple("KWA Water Bill", "KWA-PTA-44109", "380")
                ).forEach { (biller, sampleNo, sampleAmt) ->
                    PeriwinkleFilterChip(
                        label = biller,
                        selected = selectedBiller == biller,
                        onClick = {
                            selectedBiller = biller
                            consumerNo = sampleNo
                            billAmountText = sampleAmt
                        }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = consumerNo,
                    onValueChange = { consumerNo = it },
                    label = { Text("Consumer / Building No.") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = billAmountText,
                    onValueChange = { billAmountText = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.8f)
                )
            }

            val parsedAmount = billAmountText.toIntOrNull()?.coerceAtLeast(1) ?: 500
            ObsidianGlassCtaButton(
                text = "Pay $selectedBiller · ₹$parsedAmount via UPI QR",
                icon = Icons.Filled.QrCode2,
                onClick = { onLaunchUpiPay(selectedBiller, consumerNo.ifBlank { "KSM-BILL" }, parsedAmount) },
                testTagName = "ksmart_utility_pay_btn",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
