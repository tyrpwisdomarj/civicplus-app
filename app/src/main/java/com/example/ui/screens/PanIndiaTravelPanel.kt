package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import kotlin.random.Random

private data class CarrierOffer(
    val carrier: String,
    val code: String,
    val mode: String, // "Flight", "Train", "Bus"
    val duration: String,
    val departure: String,
    val fareInr: Int,
    val travelClass: String
)

@Composable
fun PanIndiaGlobalTravelPanel(
    scope: TravelScope,
    originLabel: String,
    passengerName: String,
    onJumpToKerala3D: () -> Unit,
    onTicketBooked: (
        carrier: String,
        serviceName: String,
        originHub: String,
        destinationHub: String,
        destCode: String,
        seatNumber: String,
        travelClass: String,
        actualFare: Int,
        paidFare: Int,
        utr: String
    ) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var originCity by remember(originLabel) { mutableStateOf(originLabel.ifBlank { "Pathanamthitta (COK/TRV)" }) }
    var gallerySpot by remember { mutableStateOf<TravelDestinationSpot?>(null) }
    var bookingSpot by remember { mutableStateOf<TravelDestinationSpot?>(null) }
    var pendingCheckout by remember { mutableStateOf<Triple<TravelDestinationSpot, CarrierOffer, String>?>(null) }

    val baseSpots = remember(scope) {
        if (scope == TravelScope.PAN_INDIA) SpatialCatalog.allIndiaStatesAndUts else SpatialCatalog.globalDestinations
    }
    val filteredSpots = remember(baseSpots, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) baseSpots
        else baseSpots.filter {
            it.name.lowercase().contains(q) ||
                it.regionLabel.lowercase().contains(q) ||
                it.highlights.any { h -> h.lowercase().contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriwinkleSectionHeader(
            breadcrumb = "Travel & Mobility › ${scope.label}",
            title = if (scope == TravelScope.PAN_INDIA) "Pan-India Explorer (28 States & 8 UTs)" else "Global Destinations & Flights",
            subtitle = "Real Wikipedia & Wikimedia Commons spot libraries, Google Maps pins, IndiGo / Emirates / Air India / Qatar / IRCTC / KSRTC cabin seat selection & 7012692128@fam UPI QR.",
            icon = if (scope == TravelScope.PAN_INDIA) Icons.Filled.Map else Icons.Filled.FlightTakeoff,
            badgeText = "${filteredSpots.size} Destinations"
        )

        LiquidGlassCard(isHighlighted = true) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = originCity,
                        onValueChange = { originCity = it },
                        label = { Text("Origin City / Hub") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search state, city, spot") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("pan_india_search_input")
                    )
                }
                if (scope == TravelScope.PAN_INDIA) {
                    OutlinedButton(
                        onClick = onJumpToKerala3D,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Terrain, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Kerala 14-District 3D Terrain Drill-Down →")
                    }
                }
            }
        }

        filteredSpots.forEach { spot ->
            var thumbUrl by remember(spot.code) { mutableStateOf<String?>(null) }
            LaunchedEffect(spot.code) {
                thumbUrl = WikimediaPhotoService.fetchThumbnailUrl(spot.wikiQuery)
            }

            LiquidGlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PeriwinkleSoftBg)
                                .clickable { gallerySpot = spot },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!thumbUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = thumbUrl,
                                    contentDescription = spot.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.Landscape, contentDescription = null, tint = PeriwinkleBorder, modifier = Modifier.size(30.dp))
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(spot.code, PeriwinkleInk, PeriwinkleSoftBg)
                                Text("Hub: ${spot.nearestHub}", style = MonoCodeStyle.copy(fontSize = 11.sp, color = MutedSlateInk))
                            }
                            Text(spot.name, style = MaterialTheme.typography.titleMedium)
                            Text(spot.regionLabel, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                            Text(
                                "From ₹${if (scope == TravelScope.PAN_INDIA) spot.avgTrainOrBusFareInr else spot.avgFlightFareInr}",
                                style = MonoCodeStyle.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        spot.highlights.forEach { hl ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SoftSlateSurface,
                                border = BorderStroke(1.dp, CardBorderSlate)
                            ) {
                                Text(hl, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { gallerySpot = spot },
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("spot_gallery_${spot.code}")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Spot Photos", fontSize = 12.sp, maxLines = 1)
                        }
                        ObsidianGlassCtaButton(
                            text = "Compare & Cabin",
                            icon = Icons.Filled.AirlineSeatReclineExtra,
                            onClick = { bookingSpot = spot },
                            testTagName = "spot_book_${spot.code}",
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(84.dp))
    }

    // Interactive Spot Picture Library Modal (Wikipedia REST + Wikimedia Commons + Google Maps)
    gallerySpot?.let { spot ->
        SpotPictureLibraryDialog(
            spot = spot,
            onDismiss = { gallerySpot = null },
            onOpenMaps = { query -> openGoogleMapsQuery(context, query) },
            onProceedToBook = {
                gallerySpot = null
                bookingSpot = spot
            }
        )
    }

    // Multi-Carrier Comparison + Interactive Cabin Seat Map Modal
    bookingSpot?.let { spot ->
        CarrierAndCabinSeatDialog(
            originCity = originCity,
            spot = spot,
            passengerName = passengerName,
            onDismiss = { bookingSpot = null },
            onProceedToUpi = { offer, seat ->
                bookingSpot = null
                pendingCheckout = Triple(spot, offer, seat)
            }
        )
    }

    // 7012692128@fam Auto-Verify UPI QR Checkout
    pendingCheckout?.let { (spot, offer, seat) ->
        UniversalUpiPaymentSheet(
            title = "${offer.carrier} (${offer.code}) · Seat $seat",
            subtitle = "$originCity → ${spot.name} (${spot.nearestHub}) · ${offer.travelClass}",
            amountInr = offer.fareInr,
            referenceNote = "${offer.carrier}-${spot.code}-$seat",
            onDismiss = { pendingCheckout = null },
            onPaymentVerified = { utr, paid ->
                onTicketBooked(
                    offer.carrier,
                    "${offer.carrier} ${offer.code}",
                    originCity,
                    "${spot.name} (${spot.nearestHub})",
                    spot.code,
                    seat,
                    offer.travelClass,
                    offer.fareInr,
                    paid,
                    utr
                )
                pendingCheckout = null
            }
        )
    }
}

@Composable
private fun SpotPictureLibraryDialog(
    spot: TravelDestinationSpot,
    onDismiss: () -> Unit,
    onOpenMaps: (String) -> Unit,
    onProceedToBook: () -> Unit
) {
    var photos by remember(spot.code) { mutableStateOf<List<SpotPhotoItem>>(emptyList()) }
    var isLoading by remember(spot.code) { mutableStateOf(true) }

    LaunchedEffect(spot.code) {
        isLoading = true
        photos = WikimediaPhotoService.fetchSpotGallery(
            spotName = spot.name,
            queries = listOf(spot.wikiQuery) + spot.highlights
        )
        isLoading = false
    }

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
                .fillMaxHeight(0.84f)
                .testTag("spot_picture_library_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WIKIPEDIA & WIKIMEDIA SPOT LIBRARY", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                        Text(spot.name, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close gallery") }
                }

                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(color = PeriwinkleBorder)
                            Text("Fetching real landmark photos from Wikimedia...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (photos.isEmpty()) {
                            Text("No live Wikimedia thumbnails returned offline. Tap below to inspect ${spot.name} on Google Maps.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            photos.forEach { item ->
                                LiquidGlassCard(contentPadding = PaddingValues(10.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AsyncImage(
                                            model = item.imageUrl,
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(168.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(SoftSlateSurface)
                                        )
                                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                                        Text(item.description, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk), maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        OutlinedButton(
                                            onClick = { onOpenMaps(item.mapQuery) },
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Route to ${item.title} in Google Maps", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onOpenMaps("${spot.name} tourist attractions") },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp)
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Google Maps", fontSize = 12.sp)
                    }
                    ObsidianGlassCtaButton(
                        text = "Book Ticket",
                        icon = Icons.Filled.ConfirmationNumber,
                        onClick = onProceedToBook,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CarrierAndCabinSeatDialog(
    originCity: String,
    spot: TravelDestinationSpot,
    passengerName: String,
    onDismiss: () -> Unit,
    onProceedToUpi: (CarrierOffer, String) -> Unit
) {
    val offers = remember(spot.code) {
        if (spot.scope == TravelScope.GLOBAL) {
            listOf(
                CarrierOffer("Emirates", "EK-531", "Flight", "4h 20m", "04:30 AM", spot.avgFlightFareInr + 2400, "Boeing 777 Economy"),
                CarrierOffer("Qatar Airways", "QR-517", "Flight", "4h 35m", "03:45 AM", spot.avgFlightFareInr + 1800, "A350 Economy"),
                CarrierOffer("Air India", "AI-933", "Flight", "5h 10m", "09:15 AM", spot.avgFlightFareInr, "Dreamliner Economy"),
                CarrierOffer("IndiGo", "6E-1475", "Flight", "4h 50m", "06:20 PM", (spot.avgFlightFareInr * 0.88).toInt(), "A321neo Saver")
            )
        } else {
            listOf(
                CarrierOffer("IndiGo", "6E-6124", "Flight", "2h 15m", "07:10 AM", spot.avgFlightFareInr, "A320 Economy"),
                CarrierOffer("Air India", "AI-509", "Flight", "2h 30m", "01:40 PM", spot.avgFlightFareInr + 850, "Economy Classic"),
                CarrierOffer("IRCTC", "12625 Kerala Exp", "Train", "18h 40m", "11:15 AM", spot.avgTrainOrBusFareInr, "3AC / 2AC Sleeper"),
                CarrierOffer("KSRTC", "Swift Garuda AC", "Bus", "11h 30m", "08:30 PM", (spot.avgTrainOrBusFareInr * 0.92).toInt(), "Multi-Axle Volvo")
            )
        }
    }

    var selectedOffer by remember { mutableStateOf(offers.first()) }
    var selectedSeat by remember { mutableStateOf("4A") }
    val occupiedSeats = remember(spot.code, selectedOffer.code) {
        setOf("1B", "2C", "2F", "3D", "4E", "5A")
    }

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
                .fillMaxHeight(0.88f)
                .testTag("carrier_cabin_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("COMPARE CARRIERS & INTERACTIVE CABIN", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                        Text("$originCity → ${spot.name}", style = MaterialTheme.typography.titleMedium)
                        Text("Passenger: ${passengerName.ifBlank { "Citizen Traveler" }}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close cabin") }
                }

                // Multi-Carrier Selector
                offers.forEach { offer ->
                    val active = selectedOffer.code == offer.code
                    LiquidGlassCard(
                        isHighlighted = active,
                        contentPadding = PaddingValues(12.dp),
                        onClick = { selectedOffer = offer }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${offer.carrier} · ${offer.code}", style = MaterialTheme.typography.titleSmall)
                                Text("${offer.mode} · ${offer.travelClass} · Dep ${offer.departure} (${offer.duration})", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                            }
                            Text("₹${offer.fareInr}", style = MonoMetricStyle.copy(fontSize = 16.sp, color = PeriwinkleInk))
                        }
                    }
                }

                // Interactive 3+3 Cabin Seat Map
                LiquidGlassCard(isHighlighted = true, contentPadding = PaddingValues(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("INTERACTIVE CABIN SEAT MAP", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                            StatusPill("Seat $selectedSeat", PeriwinkleInk, PeriwinkleSoftBg)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("■ Selected", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleBorder))
                            Text("■ Open", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary))
                            Text("■ Booked", style = MaterialTheme.typography.labelSmall.copy(color = SubtleSlateInk))
                        }

                        val colsLeft = listOf("A", "B", "C")
                        val colsRight = listOf("D", "E", "F")
                        for (row in 1..6) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    colsLeft.forEach { col ->
                                        val code = "$row$col"
                                        CabinSeatBox(
                                            code = code,
                                            occupied = code in occupiedSeats,
                                            selected = selectedSeat == code,
                                            onSelect = { selectedSeat = code }
                                        )
                                    }
                                }
                                Text("R$row", style = MonoCodeStyle.copy(fontSize = 10.sp, color = SubtleSlateInk))
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    colsRight.forEach { col ->
                                        val code = "$row$col"
                                        CabinSeatBox(
                                            code = code,
                                            occupied = code in occupiedSeats,
                                            selected = selectedSeat == code,
                                            onSelect = { selectedSeat = code }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ObsidianGlassCtaButton(
                    text = "Pay ₹${selectedOffer.fareInr} & Issue QR e-Ticket (Seat $selectedSeat)",
                    icon = Icons.Filled.QrCode2,
                    onClick = { onProceedToUpi(selectedOffer, selectedSeat) },
                    testTagName = "cabin_proceed_upi_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CabinSeatBox(
    code: String,
    occupied: Boolean,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val bg = when {
        occupied -> DisabledSlate.copy(alpha = 0.35f)
        selected -> PeriwinkleBorder
        else -> EmeraldSoftBg
    }
    val border = when {
        occupied -> CardBorderSlate
        selected -> PeriwinkleBorder
        else -> EmeraldBorder
    }
    val textColor = when {
        occupied -> SubtleSlateInk
        selected -> DaylightPureWhite
        else -> DeepSlateInk
    }

    Surface(
        onClick = { if (!occupied) onSelect() },
        enabled = !occupied,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .size(width = 40.dp, height = 36.dp)
            .testTag("cabin_seat_$code")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(code, style = MonoCodeStyle.copy(fontSize = 10.sp, color = textColor, fontWeight = FontWeight.Bold))
        }
    }
}
