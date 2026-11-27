package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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

@Composable
fun TravelPaymentModal(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    if (!state.isPaymentModalOpen) return

    val context = LocalContext.current
    val activeOpt = state.selectedTransitOption
    val baseFare = (activeOpt.actualFare * 0.92f).toInt()
    val gstAndFee = (activeOpt.actualFare - baseFare).coerceAtLeast(15)
    val payable = if (state.isDemoFareEnabled) 1 else activeOpt.actualFare
    val upiUriString =
        "upi://pay?pa=7012692128@fam&pn=CivicTriage%20Kerala%20Mobility&am=$payable&cu=INR&tn=${activeOpt.coachCode}-${state.originHub.code}-${state.destinationHub.code}"

    Dialog(
        onDismissRequest = {
            if (state.paymentStage != PaymentStage.PROCESSING) viewModel.closePaymentCheckout()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CivicSurfaceElevated,
            border = BorderStroke(1.dp, CardBorderSlate),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 580.dp)
                .heightIn(max = 760.dp)
                .testTag("travel_payment_modal")
        ) {
            when (state.paymentStage) {
                PaymentStage.PROCESSING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = CivicTeal,
                            strokeWidth = 3.5.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "Verifying ${state.selectedPaymentMethod.label} Settlement...",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Confirming ₹$payable transaction, locking 3D seat ${state.selectedSeatCode}, and issuing ${activeOpt.channel} PNR & UTR receipt...",
                            style = MaterialTheme.typography.bodySmall
                        )
                        LinearProgressIndicator(
                            color = SkyBluePrimary,
                            trackColor = SkySoftBg,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }

                PaymentStage.SUCCESS -> {
                    val booked = state.justBookedTicket
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Emerald-Sky Confirmation Header
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(EmeraldGreen, CivicTeal, SkyBluePrimary)))
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(28.dp))
                                    Column {
                                        Text(
                                            "PAYMENT CONFIRMED & E-TICKET ISSUED",
                                            style = MaterialTheme.typography.labelSmall.copy(color = DaylightPureWhite.copy(alpha = 0.9f))
                                        )
                                        Text(
                                            "PNR ${booked?.pnr ?: "—"}",
                                            style = MonoMetricStyle.copy(color = DaylightPureWhite, fontSize = 20.sp)
                                        )
                                    }
                                }
                                IconButton(onClick = { viewModel.closePaymentCheckout() }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close receipt", tint = DaylightPureWhite)
                                }
                            }
                        }

                        if (booked != null) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        StatusPill(booked.channel, SkyBluePrimary, SkySoftBg)
                                        Text(booked.serviceName, style = MaterialTheme.typography.titleMedium)
                                        Text("${booked.originHub} -> ${booked.destinationHub}", style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                                        Text(
                                            "Class ${booked.travelClass} · Seat ${booked.seatNumber}",
                                            style = MonoCodeStyle.copy(color = HighOrange, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            "${booked.passengerName} (Age ${booked.passengerAge}) · ${booked.travelDate}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        QrVerificationCode(
                                            seedText = "PNR:${booked.pnr}|UTR:${booked.utrNumber}",
                                            modifier = Modifier
                                                .size(98.dp)
                                                .testTag("payment_success_qr")
                                        )
                                        Text("Boarding QR", style = MaterialTheme.typography.labelSmall)
                                    }
                                }

                                Surface(
                                    color = EmeraldSoftBg,
                                    border = BorderStroke(1.dp, EmeraldBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Amount Paid", style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                "₹${booked.paidFare}" + if (booked.isDemoFare) " (₹1 Demo Fare · Actual ₹${booked.actualFare})" else "",
                                                style = MonoCodeStyle.copy(color = EmeraldGreen, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("UPI / Settlement UTR", style = MaterialTheme.typography.labelMedium)
                                            Text(booked.utrNumber, style = MonoCodeStyle.copy(color = DeepSlateInk, fontWeight = FontWeight.Bold))
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Issued At", style = MaterialTheme.typography.labelMedium)
                                            Text(booked.createdAt, style = MonoCodeStyle.copy(fontSize = 11.sp))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { shareBookedTicket(context, booked) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("payment_share_ticket_btn")
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Share Slip")
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.closePaymentCheckout()
                                            viewModel.setTravelDrawerTab(TravelDrawerTab.TICKETS)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("payment_view_my_tickets_btn")
                                    ) {
                                        Text("My E-Tickets", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                PaymentStage.SELECTING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Top Checkout Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(PoliceDeepNavy, PoliceRoyalNavy, SkyBluePrimary)))
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "KERALA SMART MOBILITY CHECKOUT",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAE6FD))
                                )
                                Text(
                                    "Pay ₹$payable · ${activeOpt.channel}",
                                    style = MaterialTheme.typography.titleLarge.copy(color = DaylightPureWhite)
                                )
                            }
                            IconButton(onClick = { viewModel.closePaymentCheckout() }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close checkout", tint = DaylightPureWhite)
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Order Summary & Fare Breakdown
                            Surface(
                                color = SoftSlateSurface,
                                border = BorderStroke(1.dp, CardBorderSlate),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(activeOpt.serviceName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${state.originHub.name} -> ${state.destinationHub.name} · ${state.travelDate} · Seat ${state.selectedSeatCode}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    HorizontalDivider(color = DividerSlate, modifier = Modifier.padding(vertical = 4.dp))
                                    FareLine("Base Fare (${activeOpt.travelClass})", "₹$baseFare")
                                    FareLine("Reservation & GST", "₹$gstAndFee")
                                    if (state.isDemoFareEnabled) {
                                        FareLine("₹1 Demo Mode Waiver", "-₹${(activeOpt.actualFare - 1).coerceAtLeast(0)}", valueColor = EmeraldGreen)
                                    }
                                    HorizontalDivider(color = DividerSlate, modifier = Modifier.padding(vertical = 4.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Payable", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "₹$payable",
                                            style = MonoMetricStyle.copy(fontSize = 19.sp, color = CivicTeal)
                                        )
                                    }
                                }
                            }

                            // 2. ₹1 Demo Fare Toggle inside checkout
                            Surface(
                                color = if (state.isDemoFareEnabled) HighSoftBg else SoftSlateSurface,
                                border = BorderStroke(1.dp, if (state.isDemoFareEnabled) HighBorder else CardBorderSlate),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("₹1 Demo Fare Sandbox", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            if (state.isDemoFareEnabled) "Active: instant ₹1 demo UPI settlement"
                                            else "Charging full ticket fare ₹${activeOpt.actualFare}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Switch(
                                        checked = state.isDemoFareEnabled,
                                        onCheckedChange = { viewModel.toggleDemoFare(it) },
                                        modifier = Modifier.testTag("checkout_demo_fare_switch")
                                    )
                                }
                            }

                            // 3. Payment Method Selector (4 Methods)
                            Text("SELECT PAYMENT METHOD", style = MaterialTheme.typography.labelSmall)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PaymentMethod.entries.forEach { method ->
                                    val active = state.selectedPaymentMethod == method
                                    FilterChip(
                                        selected = active,
                                        onClick = { viewModel.setPaymentMethod(method) },
                                        label = { Text(method.label, fontSize = 12.sp) },
                                        modifier = Modifier.testTag("pay_method_${method.name.lowercase()}")
                                    )
                                }
                            }

                            // 4. Active Payment Method Detail Area
                            when (state.selectedPaymentMethod) {
                                PaymentMethod.UPI_QR -> {
                                    Surface(
                                        color = SkySoftBg,
                                        border = BorderStroke(1.dp, SkyBorder),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            QrVerificationCode(
                                                seedText = upiUriString,
                                                modifier = Modifier
                                                    .size(96.dp)
                                                    .testTag("upi_payment_qr")
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("Scan with any UPI App", style = MaterialTheme.typography.titleSmall)
                                                Text("VPA: 7012692128@fam", style = MonoCodeStyle.copy(fontSize = 11.sp, color = SkyBluePrimary))
                                                OutlinedButton(
                                                    onClick = {
                                                        try {
                                                            val upiIntent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUriString))
                                                            context.startActivity(upiIntent)
                                                        } catch (_: Exception) {
                                                            viewModel.showToast("No external UPI app detected — tap Pay ₹$payable below to complete instant settlement.")
                                                        }
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("open_external_upi_app_btn")
                                                ) {
                                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Open UPI App", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }

                                PaymentMethod.UPI_VPA -> {
                                    val vpaValid = state.paymentUpiVpa.contains("@") && state.paymentUpiVpa.length >= 5
                                    OutlinedTextField(
                                        value = state.paymentUpiVpa,
                                        onValueChange = { viewModel.setPaymentUpiVpa(it) },
                                        label = { Text("Enter UPI ID (e.g. 7012692128@fam / @ybl)") },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (vpaValid) {
                                                Icon(Icons.Filled.Verified, contentDescription = "Valid VPA", tint = EmeraldGreen)
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("payment_upi_vpa_input")
                                    )
                                }

                                PaymentMethod.CARD -> {
                                    Surface(
                                        color = PoliceSoftBg,
                                        border = BorderStroke(1.dp, PoliceBorder),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Filled.CreditCard, contentDescription = null, tint = PoliceIndigo)
                                            Column {
                                                Text("RuPay / NCMC Kerala Mobility Card", style = MaterialTheme.typography.titleSmall)
                                                Text("•••• •••• •••• 4829 · Valid Thru 11/29 (Demo Tokenized)", style = MonoCodeStyle.copy(fontSize = 11.sp))
                                            }
                                        }
                                    }
                                }

                                PaymentMethod.NETBANKING -> {
                                    val banks = listOf("Federal Bank (Kerala)", "State Bank of India", "Kerala Gramin Bank", "South Indian Bank")
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        banks.chunked(2).forEach { pair ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                pair.forEach { bank ->
                                                    val chosen = state.paymentSelectedBank == bank
                                                    Surface(
                                                        onClick = { viewModel.setPaymentSelectedBank(bank) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (chosen) SkySoftBg else SoftSlateSurface,
                                                        border = BorderStroke(1.dp, if (chosen) SkyBluePrimary else CardBorderSlate),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            bank,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                color = if (chosen) SkyBluePrimary else DeepSlateInk
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Primary Pay Button
                            Button(
                                onClick = { viewModel.processTravelPaymentAndIssueTicket() },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("checkout_confirm_pay_btn")
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (state.isDemoFareEnabled) "Pay ₹1 Demo & Issue PNR Now"
                                    else "Pay ₹$payable via ${state.selectedPaymentMethod.label}",
                                    fontWeight = FontWeight.Bold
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
private fun FareLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = DeepSlateInk
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MonoCodeStyle.copy(color = valueColor, fontWeight = FontWeight.SemiBold))
    }
}

fun shareBookedTicket(context: android.content.Context, tkt: BookedTravelTicket) {
    val receipt = buildString {
        appendLine("==========================================")
        appendLine("CIVICTRIAGE LSG - KERALA SMART E-TICKET")
        appendLine("==========================================")
        appendLine("PNR            : ${tkt.pnr}")
        appendLine("Channel        : ${tkt.channel}")
        appendLine("Service        : ${tkt.serviceName}")
        appendLine("Route          : ${tkt.originHub} -> ${tkt.destinationHub}")
        appendLine("Class & Seat   : ${tkt.travelClass} / ${tkt.seatNumber}")
        appendLine("Passenger      : ${tkt.passengerName} (Age ${tkt.passengerAge})")
        appendLine("Travel Date    : ${tkt.travelDate}")
        appendLine("Fare Paid      : ₹${tkt.paidFare}" + if (tkt.isDemoFare) " (Demo Fare · Actual ₹${tkt.actualFare})" else "")
        appendLine("UPI / UTR Ref  : ${tkt.utrNumber}")
        appendLine("Issued At      : ${tkt.createdAt}")
        appendLine("==========================================")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Kerala E-Ticket PNR ${tkt.pnr}")
        putExtra(Intent.EXTRA_TEXT, receipt)
    }
    context.startActivity(Intent.createChooser(intent, "Share E-Ticket PNR ${tkt.pnr}"))
}
