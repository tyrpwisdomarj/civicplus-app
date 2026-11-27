package com.example.ui.screens

import android.graphics.Paint as AndroidPaint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicTriageViewModel
import com.example.viewmodel.CivicUiState
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun Travel3DExplorerScreen(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    contentPadding: PaddingValues,
    activeUserDistrict: String = "Pathanamthitta, Kerala",
    activeUserName: String = "",
    onLogTravelExpense: (title: String, amountInr: Int, utr: String) -> Unit = { _, _, _ -> }
) {
    BackHandler { viewModel.navigateBack() }
    var travelScope by remember { mutableStateOf(TravelScope.KERALA) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Periwinkle-Tinted 3-Scope Travel Switcher: Kerala 3D | 28 States & 8 UTs | Global Flights
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PeriwinkleFilterChip(
                label = "Kerala 3D",
                selected = travelScope == TravelScope.KERALA,
                onClick = { travelScope = TravelScope.KERALA },
                icon = Icons.Filled.Terrain,
                testTagName = "travel_scope_kerala"
            )
            PeriwinkleFilterChip(
                label = "28 States & 8 UTs",
                selected = travelScope == TravelScope.PAN_INDIA,
                onClick = { travelScope = TravelScope.PAN_INDIA },
                icon = Icons.Filled.Map,
                badge = "36",
                testTagName = "travel_scope_pan_india"
            )
            PeriwinkleFilterChip(
                label = "Global Flights",
                selected = travelScope == TravelScope.GLOBAL,
                onClick = { travelScope = TravelScope.GLOBAL },
                icon = Icons.Filled.FlightTakeoff,
                badge = "8",
                testTagName = "travel_scope_global"
            )
        }

        if (travelScope != TravelScope.KERALA) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PanIndiaGlobalTravelPanel(
                    scope = travelScope,
                    originLabel = activeUserDistrict,
                    passengerName = activeUserName.ifBlank { state.passengerName },
                    onJumpToKerala3D = { travelScope = TravelScope.KERALA },
                    onTicketBooked = { carrier, serviceName, originHub, destHub, destCode, seat, travelClass, actualFare, paidFare, utr ->
                        viewModel.bookPanIndiaOrGlobalTicket(
                            channel = carrier,
                            serviceName = serviceName,
                            originHub = originHub,
                            destinationHub = destHub,
                            destCode = destCode,
                            seatNumber = seat,
                            travelClass = travelClass,
                            passengerName = activeUserName.ifBlank { state.passengerName },
                            actualFare = actualFare,
                            paidFare = paidFare,
                            utr = utr
                        )
                        onLogTravelExpense("$serviceName ($originHub → $destHub)", paidFare, utr)
                        travelScope = TravelScope.KERALA
                        viewModel.setTravelDrawerTab(TravelDrawerTab.TICKETS)
                    }
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val isWide = maxWidth >= 860.dp

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Interactive3DKeralaMapCard(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(0.60f)
                                .fillMaxHeight()
                        )
                        DaylightRoutePlannerDrawer(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier
                                .weight(0.40f)
                                .widthIn(min = 390.dp, max = 475.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Pinned 4-Tab Mobile Switcher: 3D Map | 3D Guide | Book Seats | E-Tickets
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = FrostedCardWhite,
                            border = BorderStroke(1.dp, CardBorderSlate),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MobileTravelTabChip(
                                    label = "3D Map",
                                    icon = Icons.Filled.Public,
                                    active = state.isMobileTravelMapActive,
                                    testTag = "travel_mobile_tab_map",
                                    modifier = Modifier.weight(1f)
                                ) { viewModel.showMobileTravelMap() }

                                MobileTravelTabChip(
                                    label = "3D Guide",
                                    icon = Icons.Filled.AutoAwesome,
                                    active = !state.isMobileTravelMapActive && state.travelDrawerTab == TravelDrawerTab.GUIDE,
                                    testTag = "travel_tab_guide",
                                    modifier = Modifier.weight(1f)
                                ) { viewModel.setTravelDrawerTab(TravelDrawerTab.GUIDE) }

                                MobileTravelTabChip(
                                    label = "Book Seats",
                                    icon = Icons.Filled.AirlineSeatReclineExtra,
                                    active = !state.isMobileTravelMapActive && state.travelDrawerTab == TravelDrawerTab.BOOKING,
                                    testTag = "travel_tab_booking",
                                    modifier = Modifier.weight(1f)
                                ) { viewModel.setTravelDrawerTab(TravelDrawerTab.BOOKING) }

                                val tktLabel = if (state.bookedTickets.isNotEmpty()) "Tickets (${state.bookedTickets.size})" else "E-Tickets"
                                MobileTravelTabChip(
                                    label = tktLabel,
                                    icon = Icons.Filled.ConfirmationNumber,
                                    active = !state.isMobileTravelMapActive && state.travelDrawerTab == TravelDrawerTab.TICKETS,
                                    testTag = "travel_tab_tickets",
                                    modifier = Modifier.weight(1f)
                                ) { viewModel.setTravelDrawerTab(TravelDrawerTab.TICKETS) }
                            }
                        }

                        if (state.isMobileTravelMapActive) {
                            Interactive3DKeralaMapCard(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 56.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.setTravelDrawerTab(TravelDrawerTab.GUIDE) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("map_quick_ai_guide_btn")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = PeriwinkleInk, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("AI 3D Guide", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { viewModel.setTravelDrawerTab(TravelDrawerTab.BOOKING) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PeriwinkleBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("map_quick_book_seat_btn")
                                ) {
                                    Icon(Icons.Filled.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Book 3D Seat (₹1)", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                when (state.travelDrawerTab) {
                                    TravelDrawerTab.GUIDE -> RouteAnd3DGuideTab(state = state, viewModel = viewModel)
                                    TravelDrawerTab.BOOKING -> BookingAnd3DSeatsTab(state = state, viewModel = viewModel)
                                    TravelDrawerTab.TICKETS -> BookedTicketsVaultTab(state = state, viewModel = viewModel)
                                }
                                Spacer(Modifier.height(84.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // UPI & Ticket Payment Checkout Modal
    TravelPaymentModal(state = state, viewModel = viewModel)
}

@Composable
private fun MobileTravelTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) CivicTeal else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) DaylightPureWhite else MutedSlateInk,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = if (active) DaylightPureWhite else MutedSlateInk,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Interactive3DKeralaMapCard(
    state: CivicUiState,
    viewModel: CivicTriageViewModel,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.05f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var tilt3D by remember { mutableFloatStateOf(0.55f) } // 0f flat 2D -> 1f steep 3D isometric tilt
    var orbitDeg by remember { mutableFloatStateOf(-8f) } // -25..25 degrees interactive orbit
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var inspectedHub by remember { mutableStateOf<KeralaHub?>(null) }
    var inspectedHazard by remember { mutableStateOf<CorridorHazardAlert?>(null) }

    val animZoom by animateFloatAsState(
        targetValue = if (state.isGlobeView) 0.72f else zoom,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "mapZoom"
    )
    val animTilt by animateFloatAsState(
        targetValue = if (state.is3DTerrainEnabled && !state.isGlobeView) tilt3D else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "mapTilt"
    )

    val pulseTransition = rememberInfiniteTransition(label = "beaconPulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 8f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Restart),
        label = "pulseRadius"
    )
    val routeProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "routeProgress"
    )

    fun projectCoord(lat: Double, lng: Double, elevMeters: Int, w: Float, h: Float): Offset {
        val normX = ((lng - 74.2) / (80.8 - 74.2)).toFloat()
        val normY = (1.0 - ((lat - 8.1) / (13.4 - 8.1))).toFloat()
        val baseX = w * (0.14f + normX * 0.72f)
        val baseY = h * (0.12f + normY * 0.76f)
        val cx = w / 2f
        val cy = h / 2f

        // Apply interactive 3D orbit rotation & isometric tilt foreshortening
        val rad = Math.toRadians(if (state.isGlobeView) 0.0 else orbitDeg.toDouble())
        val dx = baseX - cx
        val dy = baseY - cy
        val rotX = (dx * cos(rad) - dy * sin(rad)).toFloat()
        val rotY = (dx * sin(rad) + dy * cos(rad)).toFloat()
        val tiltedY = rotY * (1f - animTilt * 0.28f)
        val isoShearX = (normY - 0.5f) * 34f * animTilt
        val elevLift = (elevMeters / 1250f) * 28f * animTilt * animZoom

        val sx = cx + (rotX + isoShearX) * animZoom + if (state.isGlobeView) 0f else panOffset.x
        val sy = cy + tiltedY * animZoom - elevLift + if (state.isGlobeView) 0f else panOffset.y
        return Offset(sx, sy)
    }

    val isDarkMap = state.themeMode == AppThemeMode.DARK
    val labelPaint = remember(isDarkMap) {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor(if (isDarkMap) "#F1F5F9" else "#0F172A")
            textSize = 23f
            isFakeBoldText = true
            textAlign = AndroidPaint.Align.CENTER
        }
    }

    Surface(
        modifier = modifier.testTag("travel_3d_map_canvas"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorderSlate),
        shadowElevation = 6.dp,
        color = if (isDarkMap) Color(0xFF0C1F38) else Color(0xFFE0F2FE)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Interactive 3D Isometric / Globe Map Canvas with Pinch/Pan + Tap-to-Inspect Markers
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(state.isGlobeView) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            if (!state.isGlobeView) {
                                zoom = (zoom * gestureZoom).coerceIn(0.75f, 3.0f)
                                panOffset = Offset(
                                    (panOffset.x + pan.x).coerceIn(-460f, 460f),
                                    (panOffset.y + pan.y).coerceIn(-460f, 460f)
                                )
                            }
                        }
                    }
                    .pointerInput(state.isGlobeView, state.corridorHazards, zoom, panOffset, tilt3D, orbitDeg) {
                        detectTapGestures { tap ->
                            if (state.isGlobeView || canvasSize.width == 0) return@detectTapGestures
                            val w = canvasSize.width.toFloat()
                            val h = canvasSize.height.toFloat()

                            // Check hazard beacons first
                            val hitHazard = state.corridorHazards.minByOrNull { hz ->
                                val pt = projectCoord(hz.lat, hz.lng, 400, w, h)
                                hypot(tap.x - pt.x, tap.y - pt.y)
                            }?.takeIf { hz ->
                                val pt = projectCoord(hz.lat, hz.lng, 400, w, h)
                                hypot(tap.x - pt.x, tap.y - pt.y) <= 44f
                            }
                            if (hitHazard != null) {
                                inspectedHazard = hitHazard
                                inspectedHub = null
                                return@detectTapGestures
                            }

                            // Check Kerala & South India hubs
                            val hitHub = SeedDataFactory.keralaAndSouthIndiaHubs.minByOrNull { hub ->
                                val pt = projectCoord(hub.lat, hub.lng, hub.elevationMeters, w, h)
                                hypot(tap.x - pt.x, tap.y - pt.y)
                            }?.takeIf { hub ->
                                val pt = projectCoord(hub.lat, hub.lng, hub.elevationMeters, w, h)
                                hypot(tap.x - pt.x, tap.y - pt.y) <= 48f
                            }
                            inspectedHub = hitHub
                            inspectedHazard = null
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Arabian Sea & Daylight/Night Ocean Gradient
                drawRect(
                    brush = Brush.linearGradient(
                        colors = if (state.isGlobeView || isDarkMap) {
                            listOf(Color(0xFF07111F), Color(0xFF0E2442), Color(0xFF0B323A))
                        } else {
                            listOf(Color(0xFFBAE6FD), Color(0xFFE0F2FE), Color(0xFFCCFBF1))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )

                if (state.isGlobeView) {
                    val radius = minOf(w, h) * 0.40f
                    val center = Offset(w / 2f, h / 2f + 12f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF1E3A8A)),
                            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                            radius = radius * 1.25f
                        ),
                        radius = radius,
                        center = center
                    )
                    for (i in -2..2) {
                        drawOval(
                            color = Color(0x33FFFFFF),
                            topLeft = Offset(center.x - radius * 0.92f, center.y + i * radius * 0.28f - 14f),
                            size = Size(radius * 1.84f, 28f),
                            style = Stroke(width = 1.2f)
                        )
                    }
                    val peninsula = Path().apply {
                        moveTo(center.x - radius * 0.28f, center.y - radius * 0.42f)
                        lineTo(center.x + radius * 0.34f, center.y - radius * 0.36f)
                        lineTo(center.x + radius * 0.20f, center.y + radius * 0.36f)
                        lineTo(center.x - radius * 0.04f, center.y + radius * 0.48f)
                        lineTo(center.x - radius * 0.22f, center.y + radius * 0.14f)
                        close()
                    }
                    drawPath(peninsula, color = Color(0xFF10B981))
                    val keralaRibbon = Path().apply {
                        moveTo(center.x - radius * 0.21f, center.y - radius * 0.08f)
                        lineTo(center.x - radius * 0.11f, center.y - radius * 0.04f)
                        lineTo(center.x - radius * 0.03f, center.y + radius * 0.45f)
                        lineTo(center.x - radius * 0.14f, center.y + radius * 0.38f)
                        close()
                    }
                    drawPath(keralaRibbon, color = Color(0xFF34D399))
                    drawCircle(
                        color = HighAmber.copy(alpha = 0.78f),
                        radius = pulseRadius,
                        center = Offset(center.x - radius * 0.11f, center.y + radius * 0.16f),
                        style = Stroke(width = 2.5f)
                    )
                } else {
                    // Coordinate grid
                    val gridColor = Color(0x280284C7)
                    for (latStep in 8..13) {
                        drawLine(
                            gridColor,
                            projectCoord(latStep.toDouble(), 74.2, 0, w, h),
                            projectCoord(latStep.toDouble(), 80.8, 0, w, h),
                            strokeWidth = 1f
                        )
                    }
                    for (lngStep in 75..80) {
                        drawLine(
                            gridColor,
                            projectCoord(8.1, lngStep.toDouble(), 0, w, h),
                            projectCoord(13.4, lngStep.toDouble(), 0, w, h),
                            strokeWidth = 1f
                        )
                    }

                    // South India Landmass + 3D Extrusion Base
                    val landCoords = listOf(
                        13.3 to 74.7, 13.3 to 80.4, 10.2 to 79.9,
                        8.1 to 77.55, 8.45 to 76.95, 9.5 to 76.25,
                        11.2 to 75.7, 12.6 to 74.9
                    )
                    if (animTilt > 0.05f) {
                        val depth = 16f * animTilt
                        val shadowPath = Path().apply {
                            landCoords.forEachIndexed { idx, (la, ln) ->
                                val pt = projectCoord(la, ln, 0, w, h) + Offset(0f, depth)
                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                            }
                            close()
                        }
                        drawPath(shadowPath, color = Color(0x380F172A))
                    }
                    val southIndiaPath = Path().apply {
                        landCoords.forEachIndexed { idx, (la, ln) ->
                            val pt = projectCoord(la, ln, 0, w, h)
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(
                        southIndiaPath,
                        brush = Brush.linearGradient(
                            if (isDarkMap) listOf(Color(0xFF132A2E), Color(0xFF16353A), Color(0xFF1E2D3D))
                            else listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7), Color(0xFFFEF3C7))
                        )
                    )
                    drawPath(southIndiaPath, color = if (isDarkMap) Color(0xFF475569) else Color(0xFF64748B), style = Stroke(width = 1.5f))

                    // Kerala State Highlighted Corridor
                    val keralaCoords = listOf(
                        12.75 to 74.92, 12.2 to 75.55, 11.75 to 76.28, 10.8 to 76.82,
                        9.8 to 77.22, 8.48 to 77.15, 8.35 to 76.95, 9.48 to 76.30,
                        10.5 to 76.02, 11.25 to 75.75, 12.0 to 75.25
                    )
                    val keralaPath = Path().apply {
                        keralaCoords.forEachIndexed { idx, (la, ln) ->
                            val pt = projectCoord(la, ln, 0, w, h)
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(
                        keralaPath,
                        brush = Brush.verticalGradient(
                            if (isDarkMap) listOf(Color(0xFF0F5132), Color(0xFF0D6E52), Color(0xFF0B4F4A))
                            else listOf(Color(0xFFA7F3D0), Color(0xFF6EE7B7), Color(0xFF34D399))
                        )
                    )
                    drawPath(keralaPath, color = CivicTeal, style = Stroke(width = 2.5f))

                    // Major Kerala National Highway Ribbons (NH-66 Coastal + NH-766 Wayanad Ghat)
                    val nh66Points = listOf("TVM", "KLM", "ALP", "EKM", "KKD", "KNR", "KSD").map {
                        val hub = SeedDataFactory.hubByCode(it)
                        projectCoord(hub.lat, hub.lng, hub.elevationMeters, w, h)
                    }
                    val nh66Path = Path().apply {
                        nh66Points.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
                    }
                    drawPath(nh66Path, color = Color(0x550F172A), style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))

                    // Western Ghats 3D Extruded Terrain Peaks
                    if (animTilt > 0.05f) {
                        listOf(
                            Triple(11.68, 76.13, 980),
                            Triple(10.09, 77.06, 1450),
                            Triple(9.45, 77.02, 950)
                        ).forEach { (la, ln, elev) ->
                            val peak = projectCoord(la, ln, elev, w, h)
                            val base = projectCoord(la, ln, 0, w, h)
                            val mountain = Path().apply {
                                moveTo(base.x - 24f * animZoom, base.y + 6f)
                                lineTo(peak.x, peak.y - 14f * animZoom)
                                lineTo(base.x + 24f * animZoom, base.y + 6f)
                                close()
                            }
                            drawPath(mountain, color = Color(0x6B047857))
                            drawPath(mountain, color = Color(0xAA065F46), style = Stroke(width = 1.4f))
                        }
                    }

                    // Curved 3D Route Spline (Origin -> Destination)
                    val originPt = projectCoord(state.originHub.lat, state.originHub.lng, state.originHub.elevationMeters, w, h)
                    val destPt = projectCoord(state.destinationHub.lat, state.destinationHub.lng, state.destinationHub.elevationMeters, w, h)
                    val ctrlPt = Offset(
                        (originPt.x + destPt.x) / 2f - 44f * animZoom,
                        (originPt.y + destPt.y) / 2f - 52f * animZoom
                    )
                    val routePath = Path().apply {
                        moveTo(originPt.x, originPt.y)
                        quadraticTo(ctrlPt.x, ctrlPt.y, destPt.x, destPt.y)
                    }
                    drawPath(routePath, color = SkyCyanBright.copy(alpha = 0.28f), style = Stroke(width = 12f, cap = StrokeCap.Round))
                    drawPath(
                        routePath,
                        brush = Brush.linearGradient(listOf(EmeraldPrimary, SkyBluePrimary, PoliceIndigo)),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )

                    val t = routeProgress
                    val inv = 1f - t
                    val moverX = inv * inv * originPt.x + 2 * inv * t * ctrlPt.x + t * t * destPt.x
                    val moverY = inv * inv * originPt.y + 2 * inv * t * ctrlPt.y + t * t * destPt.y
                    drawCircle(color = DaylightPureWhite, radius = 8.5f, center = Offset(moverX, moverY))
                    drawCircle(color = HighAmber, radius = 5.5f, center = Offset(moverX, moverY))

                    // Vector Markers + Code Labels for Kerala & South India Hubs
                    val keyLabels = setOf("TVM", "PTA", "EKM", "TSR", "KKD", "WND", "KSD", "BLR", "MAA", state.originHub.code, state.destinationHub.code)
                    SeedDataFactory.keralaAndSouthIndiaHubs.forEach { hub ->
                        val pt = projectCoord(hub.lat, hub.lng, hub.elevationMeters, w, h)
                        val isOrigin = hub.code == state.originHub.code
                        val isDest = hub.code == state.destinationHub.code

                        if (isOrigin || isDest) {
                            val beaconColor = if (isOrigin) EmeraldPrimary else PoliceIndigo
                            drawCircle(
                                color = beaconColor.copy(alpha = 0.36f),
                                radius = pulseRadius,
                                center = pt,
                                style = Stroke(width = 2.5f)
                            )
                            drawLine(beaconColor, pt, pt - Offset(0f, 24f), strokeWidth = 3f)
                            drawCircle(DaylightPureWhite, radius = 9.5f, center = pt - Offset(0f, 24f))
                            drawCircle(beaconColor, radius = 6.5f, center = pt - Offset(0f, 24f))
                        } else {
                            drawCircle(
                                color = if (hub.isDistrict) DeepSlateInk.copy(alpha = 0.78f) else SubtleSlateInk,
                                radius = if (hub.isDistrict) 4.6f else 3.8f,
                                center = pt
                            )
                        }

                        if (hub.code in keyLabels || zoom >= 1.45f) {
                            drawIntoCanvas { canvas ->
                                labelPaint.textSize = if (isOrigin || isDest) 25f else 19f
                                canvas.nativeCanvas.drawText(
                                    hub.code,
                                    pt.x,
                                    if (isOrigin || isDest) pt.y - 36f else pt.y - 10f,
                                    labelPaint
                                )
                            }
                        }
                    }

                    // Live Pulsing 3D Hazard Warning Beacons
                    state.corridorHazards.forEach { hazard ->
                        val hPt = projectCoord(hazard.lat, hazard.lng, 400, w, h)
                        val hColor = if (hazard.isCritical) CriticalRose else HighOrange
                        drawCircle(color = hColor.copy(alpha = 0.36f), radius = pulseRadius * 1.15f, center = hPt)
                        val tri = Path().apply {
                            moveTo(hPt.x, hPt.y - 17f)
                            lineTo(hPt.x - 11f, hPt.y + 6f)
                            lineTo(hPt.x + 11f, hPt.y + 6f)
                            close()
                        }
                        drawPath(tri, color = hColor)
                        drawPath(tri, color = DaylightPureWhite, style = Stroke(width = 2f))
                    }
                }
            }

            // Floating Top HUD (Globe Dive, Reset Camera, 3D Terrain, Camera Presets)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudPillButton(
                        label = if (state.isGlobeView) "Dive into Kerala & South India" else "Globe View",
                        icon = if (state.isGlobeView) Icons.Filled.TravelExplore else Icons.Filled.Public,
                        highlighted = state.isGlobeView,
                        highlightColor = EmeraldPrimary,
                        testTag = "map_dive_kerala_btn"
                    ) { viewModel.setGlobeView(!state.isGlobeView) }

                    HudPillButton(
                        label = "Reset Camera",
                        icon = Icons.Filled.MyLocation,
                        highlighted = false,
                        highlightColor = SkyBluePrimary,
                        testTag = "map_reset_camera_btn"
                    ) {
                        zoom = 1.05f
                        panOffset = Offset.Zero
                        tilt3D = 0.55f
                        orbitDeg = -8f
                        inspectedHub = null
                        inspectedHazard = null
                        viewModel.setGlobeView(false)
                    }

                    HudPillButton(
                        label = if (state.is3DTerrainEnabled) "3D Terrain: ON" else "Toggle 3D Terrain",
                        icon = Icons.Filled.Terrain,
                        highlighted = state.is3DTerrainEnabled,
                        highlightColor = SkyBluePrimary,
                        testTag = "map_toggle_terrain_btn"
                    ) { viewModel.toggle3DTerrain() }
                }

                // Quick 3D Camera Presets Strip
                if (!state.isGlobeView) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val presets = listOf(
                            Triple("Wayanad Ghat 3D", 1.75f, Offset(85f, 95f)),
                            Triple("Kochi Hub", 1.8f, Offset(65f, -18f)),
                            Triple("PTA -> WND Corridor", 1.35f, Offset(70f, 40f)),
                            Triple("South India", 0.9f, Offset.Zero)
                        )
                        presets.forEach { (name, targetZoom, targetPan) ->
                            Surface(
                                onClick = {
                                    zoom = targetZoom
                                    panOffset = targetPan
                                    tilt3D = 0.75f
                                    if (name.startsWith("PTA")) {
                                        viewModel.setTravelOrigin("PTA")
                                        viewModel.setTravelDestination("WND")
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = FrostedCardWhite,
                                border = BorderStroke(1.dp, CardBorderSlate)
                            ) {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.labelSmall.copy(color = DeepSlateInk),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right Side 3D Camera Controls (Zoom +/- & Orbit/Tilt)
            if (!state.isGlobeView) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { zoom = (zoom + 0.3f).coerceAtMost(3.0f) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = FrostedCardWhite),
                        modifier = Modifier.size(36.dp).testTag("map_zoom_in_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Zoom in", tint = DeepSlateInk, modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = { zoom = (zoom - 0.3f).coerceAtLeast(0.75f) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = FrostedCardWhite),
                        modifier = Modifier.size(36.dp).testTag("map_zoom_out_btn")
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Zoom out", tint = DeepSlateInk, modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = { orbitDeg = if (orbitDeg >= 16f) -16f else orbitDeg + 12f },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = FrostedCardWhite),
                        modifier = Modifier.size(36.dp).testTag("map_orbit_rotate_btn")
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = "Orbit 3D map", tint = SkyBluePrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Floating Tap-to-Inspect Hub or Hazard Popover
            val hubPop = inspectedHub
            val hazardPop = inspectedHazard
            if (hubPop != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CivicSurfaceElevated,
                    border = BorderStroke(1.5.dp, SkyBluePrimary),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 10.dp, end = 10.dp, bottom = 68.dp)
                        .fillMaxWidth()
                        .testTag("map_hub_popover")
                ) {
                    Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${hubPop.name} (${hubPop.code}) · ${hubPop.elevationMeters}m ASL", style = MaterialTheme.typography.titleSmall)
                            IconButton(onClick = { inspectedHub = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close hub info", modifier = Modifier.size(16.dp))
                            }
                        }
                        Text("Rail: ${hubPop.railheadLabel} | Patrol: ${hubPop.highwayPatrolDesk}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.setTravelOrigin(hubPop.code); inspectedHub = null },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Set Origin", fontSize = 11.sp) }
                            Button(
                                onClick = { viewModel.setTravelDestination(hubPop.code); inspectedHub = null },
                                colors = ButtonDefaults.buttonColors(containerColor = PoliceIndigo),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Set Destination", fontSize = 11.sp) }
                        }
                    }
                }
            } else if (hazardPop != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CriticalSoftBg,
                    border = BorderStroke(1.5.dp, CriticalRose),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 10.dp, end = 10.dp, bottom = 68.dp)
                        .fillMaxWidth()
                        .testTag("map_hazard_popover")
                ) {
                    Row(
                        modifier = Modifier.padding(11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${hazardPop.sourceType} · ${hazardPop.severityLabel}", style = MaterialTheme.typography.labelSmall.copy(color = CriticalRose))
                            Text(hazardPop.title, style = MaterialTheme.typography.titleSmall)
                            Text(hazardPop.locationLabel, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { inspectedHazard = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss hazard info", tint = CriticalRose)
                        }
                    }
                }
            }

            // Bottom Map Legend & Corridor Status Bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = FrostedCardWhite,
                border = BorderStroke(1.dp, CardBorderSlate),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${state.originHub.name} (${state.originHub.code}) -> ${state.destinationHub.name} (${state.destinationHub.code})",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MapLegendDot(EmeraldPrimary, "Origin")
                            MapLegendDot(PoliceIndigo, "Dest")
                            MapLegendDot(CriticalRose, "${state.corridorHazards.size} Hazards")
                            Text("Tap markers", style = MaterialTheme.typography.labelSmall.copy(color = SkyBluePrimary))
                        }
                    }
                    val km = SeedDataFactory.haversineKm(
                        state.originHub.lat, state.originHub.lng,
                        state.destinationHub.lat, state.destinationHub.lng
                    ).toInt()
                    StatusPill(label = "~$km km", accent = SkyBluePrimary, bg = SkySoftBg)
                }
            }
        }
    }
}

@Composable
private fun HudPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    highlighted: Boolean,
    highlightColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (highlighted) highlightColor else FrostedCardWhite,
        border = BorderStroke(1.dp, if (highlighted) highlightColor else CardBorderSlate),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (highlighted) DaylightPureWhite else highlightColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (highlighted) DaylightPureWhite else DeepSlateInk,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
