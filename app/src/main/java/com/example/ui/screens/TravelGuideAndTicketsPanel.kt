package com.example.ui.screens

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
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState
import com.example.viewmodel.OfficerDeskTab

@Composable
fun DaylightRoutePlannerDrawer(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 3-Tab Segmented Switcher inside Daylight Route Planner Drawer
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = FrostedCardWhite,
            border = BorderStroke(1.dp, CardBorderSlate),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TravelDrawerTab.entries.forEach { tab ->
                    val active = state.travelDrawerTab == tab
                    val labelText = if (tab == TravelDrawerTab.TICKETS && state.bookedTickets.isNotEmpty()) {
                        "${tab.label} (${state.bookedTickets.size})"
                    } else tab.label
                    Surface(
                        onClick = { viewModel.setTravelDrawerTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) CivicTeal else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("travel_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) DaylightPureWhite else MutedSlateInk,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        when (state.travelDrawerTab) {
            TravelDrawerTab.GUIDE -> RouteAnd3DGuideTab(state = state, viewModel = viewModel)
            TravelDrawerTab.BOOKING -> BookingAnd3DSeatsTab(state = state, viewModel = viewModel)
            TravelDrawerTab.TICKETS -> BookedTicketsVaultTab(state = state, viewModel = viewModel)
        }
    }
}

@Composable
internal fun RouteAnd3DGuideTab(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    var originMenu by remember { mutableStateOf(false) }
    var destMenu by remember { mutableStateOf(false) }
    val distKm = SeedDataFactory.haversineKm(
        state.originHub.lat, state.originHub.lng,
        state.destinationHub.lat, state.destinationHub.lng
    ).toInt()
    val elevDelta = state.destinationHub.elevationMeters - state.originHub.elevationMeters

    // 1. Origin & Destination Selector Card
    FrostedCivicCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Corridor Route & Elevation", style = MaterialTheme.typography.titleMedium)
            StatusPill(
                label = "~$distKm km · ${if (elevDelta >= 0) "+${elevDelta}m" else "${elevDelta}m"}",
                accent = SkyBluePrimary,
                bg = SkySoftBg
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { originMenu = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("travel_origin_selector")
                ) {
                    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
                        Text("ORIGIN", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen))
                        Text(state.originHub.name, maxLines = 1, overflow = TextOverflow.Ellipsis, color = DeepSlateInk)
                    }
                }
                DropdownMenu(
                    expanded = originMenu,
                    onDismissRequest = { originMenu = false },
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    SeedDataFactory.keralaAndSouthIndiaHubs.forEach { hub ->
                        DropdownMenuItem(
                            text = { Text("${hub.name} (${hub.code}) · ${hub.elevationMeters}m ASL") },
                            onClick = { viewModel.setTravelOrigin(hub.code); originMenu = false }
                        )
                    }
                }
            }
            IconButton(
                onClick = { viewModel.swapTravelRoute() },
                modifier = Modifier.testTag("travel_swap_route_btn")
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap origin and destination", tint = SkyBluePrimary)
            }
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { destMenu = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("travel_dest_selector")
                ) {
                    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
                        Text("DESTINATION", style = MaterialTheme.typography.labelSmall.copy(color = PoliceIndigo))
                        Text(state.destinationHub.name, maxLines = 1, overflow = TextOverflow.Ellipsis, color = DeepSlateInk)
                    }
                }
                DropdownMenu(
                    expanded = destMenu,
                    onDismissRequest = { destMenu = false },
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    SeedDataFactory.keralaAndSouthIndiaHubs.forEach { hub ->
                        DropdownMenuItem(
                            text = { Text("${hub.name} (${hub.code}) · ${hub.elevationMeters}m ASL") },
                            onClick = { viewModel.setTravelDestination(hub.code); destMenu = false }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Railheads: ${state.originHub.railheadLabel} -> ${state.destinationHub.railheadLabel}",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { viewModel.setTravelDrawerTab(TravelDrawerTab.BOOKING) },
            colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_to_seat_booking_btn")
        ) {
            Icon(Icons.Filled.AirlineSeatReclineExtra, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text("Pick 3D Seat & Book Ticket (₹1 Demo)", fontWeight = FontWeight.Bold)
        }
    }

    // 2. Live Corridor Hazard Alerts (Deep-linked to Queue & Police Desk)
    FrostedCivicCard(
        borderColor = if (state.corridorHazards.isNotEmpty()) CriticalBorder else EmeraldBorder,
        containerColor = if (state.corridorHazards.isNotEmpty()) CriticalSoftBg else EmeraldSoftBg
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                if (state.corridorHazards.isNotEmpty()) Icons.Filled.Warning else Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = if (state.corridorHazards.isNotEmpty()) CriticalRose else EmeraldGreen,
                modifier = Modifier.size(18.dp)
            )
            Text(
                if (state.corridorHazards.isNotEmpty()) "Live Corridor Hazard Alerts (${state.corridorHazards.size})"
                else "Corridor Clear — No Active Severe Hazards",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (state.corridorHazards.isNotEmpty()) CriticalRose else EmeraldGreen
                )
            )
        }
        if (state.corridorHazards.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.corridorHazards.forEach { alert ->
                    Surface(
                        onClick = {
                            if (alert.sourceType.contains("Police", ignoreCase = true)) {
                                viewModel.selectActivePoliceCase(alert.id)
                                viewModel.navigateTo(AppScreen.POLICE)
                            } else {
                                viewModel.openQueueWithTicket(alert.id)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = CivicSurfaceElevated,
                        border = BorderStroke(1.dp, if (alert.isCritical) CriticalBorder else HighBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(alert.sourceType, style = MaterialTheme.typography.labelSmall.copy(color = CriticalRose))
                                Text(alert.severityLabel, style = MonoCodeStyle.copy(fontSize = 10.sp, color = CriticalRose, fontWeight = FontWeight.Bold))
                            }
                            Text(alert.title, style = MaterialTheme.typography.labelLarge)
                            Text("${alert.locationLabel} · Tap to inspect", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    // 3. Gemini 3.8 Flash AI 3D Corridor Travel & Safety Guide
    FrostedCivicCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(EmeraldPrimary, SkyBluePrimary, PoliceIndigo))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text("AI 3D Corridor Travel Guide", style = MaterialTheme.typography.titleMedium)
                    Text("Gemini 3.8 Flash · Live hazard-aware", style = MaterialTheme.typography.labelSmall)
                }
            }
            Button(
                onClick = { viewModel.generateAiTravelGuide() },
                enabled = !state.isLoadingTravelGuide,
                colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("generate_ai_travel_guide_btn")
            ) {
                if (state.isLoadingTravelGuide) {
                    CircularProgressIndicator(color = DaylightPureWhite, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                } else {
                    Text(if (state.travelGuide == null) "Generate Guide" else "Refresh", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.travelGuideError != null) {
            Spacer(Modifier.height(8.dp))
            Surface(
                color = CriticalSoftBg,
                border = BorderStroke(1.dp, CriticalBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(state.travelGuideError, style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose), modifier = Modifier.padding(10.dp))
            }
        }

        val guide = state.travelGuide
        if (guide != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = SkySoftBg,
                border = BorderStroke(1.dp, SkyBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(guide.corridorHeadline, style = MaterialTheme.typography.titleSmall.copy(color = DeepSlateInk))
                    StatusPill(
                        label = guide.safetyVerdict,
                        accent = if (state.corridorHazards.isNotEmpty()) HighOrange else EmeraldGreen,
                        bg = CivicSurfaceElevated
                    )
                    Text(guide.roadAndGhatAdvisory, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))

                    if (guide.recommendedStops.isNotEmpty()) {
                        Text("RECOMMENDED SCENIC & REST STOPS", style = MaterialTheme.typography.labelSmall.copy(color = CivicTeal))
                        guide.recommendedStops.forEach { stop ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.Place, contentDescription = null, tint = CivicTeal, modifier = Modifier.size(14.dp))
                                Text(stop, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                            }
                        }
                    }

                    Text("MULTIMODAL TRANSFER TIP", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                    Text(guide.multimodalTransferTip, style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                    Text("Best Window: ${guide.bestTravelWindow}", style = MonoCodeStyle.copy(fontSize = 11.sp, color = MutedSlateInk))
                }
            }
        } else if (!state.isLoadingTravelGuide) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap Generate Guide for a live Gemini briefing covering road/ghat elevation advisories, scenic stops, and IRCTC/KSRTC feeder transfers for ${state.originHub.name} -> ${state.destinationHub.name}.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    // 4. Curated 3D Kerala Landmarks & Scenic Corridors
    FrostedCivicCard {
        Text("Featured 3D Kerala Scenic Landmarks", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        val prioritizedLandmarks = remember(state.originHub, state.destinationHub) {
            SeedDataFactory.curatedKeralaLandmarks.sortedByDescending {
                it.districtCode == state.originHub.code || it.districtCode == state.destinationHub.code
            }.take(4)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            prioritizedLandmarks.forEach { lm ->
                Surface(
                    onClick = { viewModel.setTravelDestination(lm.districtCode) },
                    shape = RoundedCornerShape(12.dp),
                    color = SoftSlateSurface,
                    border = BorderStroke(1.dp, CardBorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lm.name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            StatusPill(lm.elevationLabel, CivicTeal, EmeraldSoftBg)
                        }
                        Text("${lm.category} · ${lm.districtCode}", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                        Text(lm.summary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
internal fun BookingAnd3DSeatsTab(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    val channels = listOf("ALL", "IRCTC", "KSRTC Swift", "Water Metro + KSRTC")
    val filteredOptions = remember(state.transitOptions, state.travelChannelFilter) {
        if (state.travelChannelFilter == "ALL") state.transitOptions
        else state.transitOptions.filter { it.channel == state.travelChannelFilter }
    }

    // 1. Multi-Modal Transit Services
    FrostedCivicCard {
        Text("Select Rail / KSRTC / Water Metro Service", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            channels.forEach { ch ->
                FilterChip(
                    selected = state.travelChannelFilter == ch,
                    onClick = { viewModel.setTravelChannelFilter(ch) },
                    label = { Text(if (ch == "ALL") "All Modes" else ch, fontSize = 11.sp) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filteredOptions.forEach { opt ->
                val selected = state.selectedTransitOption.id == opt.id
                val availCount = (20 - opt.bookedSeats.size).coerceAtLeast(1)
                Surface(
                    onClick = { viewModel.selectTransitOption(opt.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) SkySoftBg else CivicSurfaceElevated,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) SkyBluePrimary else CardBorderSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transit_option_${opt.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    label = opt.channel,
                                    accent = if (opt.channel == "IRCTC") SkyBluePrimary else EmeraldGreen,
                                    bg = if (opt.channel == "IRCTC") SkySoftBg else EmeraldSoftBg
                                )
                                Text(opt.travelClass, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(opt.serviceName, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${opt.departureTime} · ${opt.durationLabel} · $availCount seats open", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("₹${opt.actualFare}", style = MonoMetricStyle.copy(fontSize = 17.sp, color = DeepSlateInk))
                    }
                }
            }
        }
    }

    // 2. Upgraded Interactive 3D Coach / Bus Seat Deck Selector
    FrostedCivicCard {
        val activeOpt = state.selectedTransitOption
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("3D Coach Deck (${activeOpt.coachCode})", style = MaterialTheme.typography.titleMedium)
                Text("Selected: ${state.selectedSeatCode}", style = MonoCodeStyle.copy(color = HighOrange, fontWeight = FontWeight.Bold))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SeatLegendPill(EmeraldPrimary, "Avail")
                SeatLegendPill(HighAmber, "Sel")
                SeatLegendPill(BookedSlate, "Booked")
            }
        }

        Spacer(Modifier.height(10.dp))

        // 3D Perspective Coach Shell
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SoftSlateSurface,
            border = BorderStroke(1.5.dp, CardBorderSlate),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Front Deck / Engine Header
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PoliceRoyalNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (activeOpt.channel == "IRCTC") "FRONT · COACH ${activeOpt.coachCode} (${activeOpt.travelClass})"
                            else "FRONT · DRIVER / CAPTAIN DECK",
                            style = MaterialTheme.typography.labelSmall.copy(color = DaylightPureWhite)
                        )
                        Icon(Icons.Filled.DirectionsTransit, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    }
                }

                // 5 Rows x 4 Seats with Center Aisle Corridor & Berth Labels
                val seatTypes = if (activeOpt.channel == "IRCTC") {
                    listOf("Lower", "Middle", "Upper", "Side Lower")
                } else {
                    listOf("Window", "Aisle", "Aisle", "Window")
                }

                for (row in 0 until 5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until 4) {
                            val num = row * 4 + col + 1
                            val label = "${activeOpt.coachCode}-${num.toString().padStart(2, '0')} ${seatTypes[col]}"
                            val isBooked = label in activeOpt.bookedSeats
                            val isSelected = state.selectedSeatCode == label
                            val seatBg = when {
                                isBooked -> BookedSlate
                                isSelected -> HighAmber
                                else -> EmeraldPrimary
                            }
                            if (col == 2) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${row + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = DisabledSlate)
                                    )
                                }
                            }
                            Surface(
                                onClick = { if (!isBooked) viewModel.selectSeat(label) },
                                enabled = !isBooked,
                                shape = RoundedCornerShape(9.dp),
                                color = seatBg,
                                shadowElevation = if (isSelected) 5.dp else 1.dp,
                                border = if (isSelected) BorderStroke(2.dp, DeepSlateInk) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("seat_${activeOpt.coachCode}_$num")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        num.toString().padStart(2, '0'),
                                        style = MonoCodeStyle.copy(color = DaylightPureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    )
                                    Text(
                                        seatTypes[col].take(3).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(color = DaylightPureWhite.copy(alpha = 0.85f), fontSize = 8.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Passenger Details + ₹1 Demo Fare Toggle + Proceed to UPI Payment CTA
        Surface(
            color = if (state.isDemoFareEnabled) HighSoftBg else SoftSlateSurface,
            border = BorderStroke(1.dp, if (state.isDemoFareEnabled) HighBorder else CardBorderSlate),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("₹1 Demo Fare Mode", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (state.isDemoFareEnabled) "Pay ₹1 Demo UPI instead of ₹${activeOpt.actualFare}"
                        else "Full standard fare ₹${activeOpt.actualFare}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = state.isDemoFareEnabled,
                    onCheckedChange = { viewModel.toggleDemoFare(it) },
                    modifier = Modifier.testTag("demo_fare_toggle")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.passengerName,
                onValueChange = { viewModel.setPassengerName(it) },
                label = { Text("Passenger Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(2f)
                    .testTag("travel_passenger_name")
            )
            OutlinedTextField(
                value = state.passengerAgeText,
                onValueChange = { viewModel.setPassengerAge(it) },
                label = { Text("Age") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("travel_passenger_age")
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.travelDate,
                onValueChange = { viewModel.setTravelDate(it) },
                label = { Text("Travel Date") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("travel_date_input")
            )
            OutlinedTextField(
                value = state.passengerContact,
                onValueChange = { viewModel.setPassengerContact(it) },
                label = { Text("Mobile (SMS/PNR)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("travel_contact_input")
            )
        }

        Spacer(Modifier.height(14.dp))
        val payable = if (state.isDemoFareEnabled) 1 else activeOpt.actualFare
        Button(
            onClick = { viewModel.openPaymentCheckout() },
            colors = ButtonDefaults.buttonColors(containerColor = CivicTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_travel_booking_btn")
        ) {
            Icon(Icons.Filled.Payment, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                "Proceed to UPI Payment (₹$payable)",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun BookedTicketsVaultTab(
    state: CivicUiState,
    viewModel: CivicTriageViewModel
) {
    val context = LocalContext.current

    if (state.bookedTickets.isEmpty()) {
        FrostedCivicCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null, tint = SkyBluePrimary, modifier = Modifier.size(38.dp))
                Text("No E-Tickets Booked Yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Select a 3D seat and complete ₹1 Demo UPI checkout—or tap 'Load Demo' in the top bar for PNR 4829104756.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { viewModel.setTravelDrawerTab(TravelDrawerTab.BOOKING) },
                    colors = ButtonDefaults.buttonColors(containerColor = CivicTeal)
                ) {
                    Text("Book a 3D Seat Now")
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.bookedTickets.forEach { tkt ->
                FrostedCivicCard(
                    contentPadding = PaddingValues(0.dp),
                    borderColor = SkyBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booked_ticket_${tkt.pnr}")
                ) {
                    // Boarding Pass Top Band
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            .background(Brush.horizontalGradient(listOf(PoliceRoyalNavy, SkyBluePrimary, CivicTeal)))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tkt.channel.uppercase(), style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBAE6FD)))
                            Text("PNR ${tkt.pnr}", style = MonoMetricStyle.copy(color = DaylightPureWhite, fontSize = 17.sp))
                        }
                        StatusPill(
                            label = if (tkt.isDemoFare) "Paid ₹${tkt.paidFare} (Demo)" else "Paid ₹${tkt.paidFare}",
                            accent = EmeraldGreen,
                            bg = DaylightPureWhite
                        )
                    }

                    // Boarding Pass Body with 21x21 QR
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(tkt.serviceName, style = MaterialTheme.typography.titleSmall)
                                Text("${tkt.originHub} -> ${tkt.destinationHub}", style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk))
                                Text(
                                    "Class ${tkt.travelClass} · Seat ${tkt.seatNumber}",
                                    style = MonoCodeStyle.copy(fontSize = 11.sp, color = SkyBluePrimary, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    "${tkt.passengerName} (Age ${tkt.passengerAge}) · ${tkt.travelDate}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Actual ₹${tkt.actualFare} · UTR ${tkt.utrNumber}",
                                    style = MonoCodeStyle.copy(fontSize = 10.sp, color = MutedSlateInk)
                                )
                            }
                            QrVerificationCode(
                                seedText = "PNR:${tkt.pnr}|UTR:${tkt.utrNumber}",
                                modifier = Modifier.size(76.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.focusTicketRouteOnMap(tkt) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Show on 3D Map", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = { shareBookedTicket(context, tkt) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Share E-Ticket", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatLegendPill(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
