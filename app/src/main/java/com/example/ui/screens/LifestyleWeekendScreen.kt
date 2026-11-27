package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SpatialHubUiState
import com.example.viewmodel.SpatialHubViewModel

private enum class LifestyleTab(val label: String) {
    FOOD_SPOTS("🍽️ Food & Cafes"),
    WEEKEND_AI("✨ Weekend AI"),
    EVENT_FOOD("🎉 Event Food-to-Spot"),
    EXPENSES("₹ Expense Tracker")
}

@Composable
fun LifestyleWeekendScreen(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableStateOf(LifestyleTab.FOOD_SPOTS) }
    var pendingFoodOrder by remember { mutableStateOf<Triple<EventFoodPlatter, Int, Pair<String, String>>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PeriwinkleSectionHeader(
            breadcrumb = "Local Life Hub › Lifestyle › ${activeTab.label}",
            title = "Lifestyle, Weekend AI & Expenses",
            subtitle = "Kerala Food Spots, Gemini Weekend Itinerary, Event AI + On-Spot Food Delivery (7012692128@fam) & live ₹ Budget Gauge.",
            icon = Icons.Filled.Restaurant,
            badgeText = "₹${hubState.totalSpentInr} Spent"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifestyleTab.entries.forEach { tab ->
                PeriwinkleFilterChip(
                    label = tab.label,
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    badge = if (tab == LifestyleTab.EVENT_FOOD && hubState.foodOrders.isNotEmpty()) "${hubState.foodOrders.size}" else null,
                    testTagName = "lifestyle_tab_${tab.name.lowercase()}"
                )
            }
        }

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "lifestyleTabContent"
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    LifestyleTab.FOOD_SPOTS -> FoodSpotsSection()
                    LifestyleTab.WEEKEND_AI -> WeekendAiSection(hubState, hubViewModel)
                    LifestyleTab.EVENT_FOOD -> EventFoodToSpotSection(
                        hubState = hubState,
                        hubViewModel = hubViewModel,
                        onCheckoutPlatter = { platter, qty, eventTitle, spot ->
                            pendingFoodOrder = Triple(platter, qty, eventTitle to spot)
                        }
                    )
                    LifestyleTab.EXPENSES -> ExpenseTrackerSection(hubState, hubViewModel)
                }
            }
        }

        Spacer(Modifier.height(84.dp))
    }

    pendingFoodOrder?.let { (platter, qty, meta) ->
        val (eventTitle, spot) = meta
        val total = platter.priceInr * qty
        UniversalUpiPaymentSheet(
            title = "Food-to-Spot: ${platter.name} (x$qty)",
            subtitle = "$eventTitle · Pin: $spot",
            amountInr = total,
            referenceNote = "FOOD-${platter.name.take(16)}",
            onDismiss = { pendingFoodOrder = null },
            onPaymentVerified = { utr, paid ->
                hubViewModel.placeEventFoodOrder(eventTitle, platter, qty, spot, paid, utr)
                pendingFoodOrder = null
            }
        )
    }
}

@Composable
private fun FoodSpotsSection() {
    val context = LocalContext.current
    var selectedCity by remember { mutableStateOf("All") }
    val cities = listOf("All", "Pathanamthitta", "Thiruvalla", "Chengannur", "Adoor", "Kochi", "Kozhikode")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        cities.forEach { city ->
            PeriwinkleFilterChip(label = city, selected = selectedCity == city, onClick = { selectedCity = city })
        }
    }

    val spots = remember(selectedCity) {
        SpatialCatalog.foodSpots.filter { selectedCity == "All" || it.city == selectedCity }
    }

    spots.forEach { spot ->
        var photoUrl by remember(spot.id) { mutableStateOf<String?>(null) }
        LaunchedEffect(spot.id) {
            photoUrl = WikimediaPhotoService.fetchThumbnailUrl(spot.wikiQuery)
        }

        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PeriwinkleSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = spot.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Filled.Restaurant, contentDescription = null, tint = PeriwinkleBorder, modifier = Modifier.size(30.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(spot.city, PeriwinkleInk, PeriwinkleSoftBg)
                            StatusPill("★ ${spot.rating}", HighOrange, HighSoftBg)
                        }
                        Text(spot.name, style = MaterialTheme.typography.titleMedium)
                        Text("${spot.cuisine} · ${spot.priceForTwo}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                }
                Text("Must Try: ${spot.signatureDish}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                OutlinedButton(
                    onClick = { openGoogleMapsQuery(context, spot.mapQuery) },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().testTag("food_spot_maps_${spot.id}")
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Navigate in Google Maps")
                }
            }
        }
    }
}

@Composable
private fun WeekendAiSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    val context = LocalContext.current
    var destination by remember { mutableStateOf("Gavi & Konni, Pathanamthitta") }
    var mood by remember { mutableStateOf("Nature & Food Trail") }
    var budgetText by remember { mutableStateOf("3500") }

    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("GEMINI AI WEEKEND PLANNER (SAT – SUN)", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Gavi & Konni", "Vagamon & Ilaveezhapoonchira", "Fort Kochi Heritage", "Alappuzha Houseboat", "Munnar Mist").forEach { d ->
                    PeriwinkleFilterChip(label = d, selected = destination.startsWith(d), onClick = { destination = d })
                }
            }
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Weekend Destination") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = mood,
                    onValueChange = { mood = it },
                    label = { Text("Vibe / Mood") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("Budget (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.8f)
                )
            }
            ObsidianGlassCtaButton(
                text = "Generate Sat–Sun AI Itinerary",
                icon = Icons.Filled.AutoAwesome,
                isLoading = hubState.isGeneratingWeekend,
                onClick = { hubViewModel.generateWeekendPlan(destination, mood, budgetText.toIntOrNull() ?: 3500) },
                testTagName = "weekend_generate_btn",
                modifier = Modifier.fillMaxWidth()
            )
            hubState.weekendError?.let { err ->
                Text(err, style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose))
            }
        }
    }

    hubState.weekendPlans.forEach { plan ->
        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.headline, style = MaterialTheme.typography.titleMedium)
                        Text("${plan.destination} · ${plan.mood}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                    }
                    StatusPill("Est. ₹${plan.totalBudgetInr}", PeriwinkleInk, PeriwinkleSoftBg)
                }
                plan.slots.forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftSlateSurface,
                        border = BorderStroke(1.dp, CardBorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${slot.day} · ${slot.time} · ₹${slot.estimatedCostInr}", style = MonoCodeStyle.copy(fontSize = 11.sp, color = PeriwinkleInk))
                                Text(slot.activity, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { openGoogleMapsQuery(context, slot.locationQuery) }) {
                                Icon(Icons.Filled.LocationOn, contentDescription = "Open map pin", tint = CivicTeal)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        hubViewModel.logExpense(
                            title = "Weekend Plan Budget: ${plan.destination}",
                            category = "Travel",
                            amountInr = plan.totalBudgetInr,
                            paymentRef = "Weekend AI Sync"
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sync ₹${plan.totalBudgetInr} to Expense Tracker")
                }
            }
        }
    }
}

@Composable
private fun EventFoodToSpotSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel,
    onCheckoutPlatter: (EventFoodPlatter, Int, String, String) -> Unit
) {
    var eventType by remember { mutableStateOf("Turf 7s Match") }
    var headcountText by remember { mutableStateOf("14") }
    var spotName by remember { mutableStateOf("St. Peter's Turf Arena, Pathanamthitta") }
    var eventBudget by remember { mutableStateOf("2500") }

    // 1. Gemini Event Management AI
    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("EVENT MANAGEMENT AI PLANNER", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Turf 7s Match", "Friends Meetup", "Family Gathering", "Campus Hackathon").forEach { ev ->
                    PeriwinkleFilterChip(label = ev, selected = eventType == ev, onClick = { eventType = ev })
                }
            }
            OutlinedTextField(
                value = spotName,
                onValueChange = { spotName = it },
                label = { Text("Pinned Event Spot / Venue") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = headcountText,
                    onValueChange = { headcountText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Headcount") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = eventBudget,
                    onValueChange = { eventBudget = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("Budget (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            ObsidianGlassCtaButton(
                text = "Generate Gemini Event Plan",
                icon = Icons.Filled.Celebration,
                isLoading = hubState.isGeneratingEventPlan,
                onClick = {
                    hubViewModel.generateEventPlan(
                        eventType = eventType,
                        headcount = headcountText.toIntOrNull() ?: 12,
                        spotName = spotName,
                        budgetInr = eventBudget.toIntOrNull() ?: 2500
                    )
                },
                testTagName = "event_generate_plan_btn",
                modifier = Modifier.fillMaxWidth()
            )
            if (hubState.eventPlanText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CivicSurfaceElevated,
                    border = BorderStroke(1.dp, PeriwinkleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(hubState.eventPlanText, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }

    // 2. Live On-Spot Food Orders Tracking (Preparing -> En Route -> Delivered)
    if (hubState.foodOrders.isNotEmpty()) {
        LiquidGlassCard(isHighlighted = true) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LIVE ON-SPOT FOOD TRACKING (${hubState.foodOrders.size})", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                hubState.foodOrders.forEach { order ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CivicSurfaceElevated,
                        border = BorderStroke(1.dp, CardBorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${order.orderId} · ${order.eventTitle}", style = MonoCodeStyle.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
                                StatusPill(order.status.label, EmeraldPrimary, EmeraldSoftBg)
                            }
                            Text("${order.platterName} x${order.quantity} · ₹${order.amountPaidInr}", style = MaterialTheme.typography.titleSmall)
                            Text("Delivering to: ${order.spotLocation}", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))

                            // 3-Stage Stepper Bar
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FoodOrderStatus.entries.forEach { st ->
                                    val reached = order.status.step >= st.step
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (reached) PeriwinkleBorder else SoftSlateSurface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = st.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (reached) DaylightPureWhite else MutedSlateInk,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            if (order.status != FoodOrderStatus.DELIVERED) {
                                OutlinedButton(
                                    onClick = { hubViewModel.advanceFoodOrderStatus(order.orderId) },
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("advance_order_${order.orderId}")
                                ) {
                                    Text("Advance Live Tracking Status →")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Order Food Platters to Pinned Spot via 7012692128@fam UPI QR
    Text("Order Platters Directly to Your Pinned Spot", style = MaterialTheme.typography.titleMedium)
    SpatialCatalog.eventFoodPlatters.forEach { platter ->
        LiquidGlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(platter.name, style = MaterialTheme.typography.titleMedium)
                        Text(platter.servesLabel, style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk))
                    }
                    Text("₹${platter.priceInr}", style = MonoMetricStyle.copy(fontSize = 18.sp, color = PeriwinkleInk))
                }
                Text(platter.itemsSummary, style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
                ObsidianGlassCtaButton(
                    text = "Order to Spot · ₹${platter.priceInr} via UPI QR",
                    icon = Icons.Filled.DeliveryDining,
                    onClick = { onCheckoutPlatter(platter, 1, eventType, spotName) },
                    testTagName = "order_platter_${platter.id}",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ExpenseTrackerSection(
    hubState: SpatialHubUiState,
    hubViewModel: SpatialHubViewModel
) {
    val spent = hubState.totalSpentInr
    val budget = hubState.monthlyBudgetInr.coerceAtLeast(1)
    val ratio = (spent.toFloat() / budget).coerceIn(0f, 1f)
    val remaining = (budget - spent).coerceAtLeast(0)
    var budgetInput by remember(hubState.monthlyBudgetInr) { mutableStateOf(hubState.monthlyBudgetInr.toString()) }
    var customTitle by remember { mutableStateOf("") }
    var customAmount by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("Personal") }

    // Interactive ₹ Budget Gauge Card
    LiquidGlassCard(isHighlighted = true) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("INTERACTIVE ₹ BUDGET GAUGE", style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                    val arcColor = when {
                        ratio >= 0.9f -> CriticalRose
                        ratio >= 0.65f -> HighAmber
                        else -> PeriwinkleBorder
                    }
                    val trackColor = SoftSlateSurface
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 12.dp.toPx()
                        val arcSize = Size(size.width - strokeW, size.height - strokeW)
                        val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                        drawArc(
                            color = trackColor,
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = arcColor,
                            startAngle = 140f,
                            sweepAngle = 260f * ratio,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(ratio * 100).toInt()}%", style = MonoMetricStyle.copy(fontSize = 20.sp, color = PeriwinkleInk))
                        Text("Used", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Total Spent", style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                    Text("₹$spent", style = MonoMetricStyle.copy(fontSize = 24.sp))
                    Text("Remaining: ₹$remaining / ₹$budget", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold))
                    Text("Auto-logs Travel, Hospital OP, K-SMART Utilities & Event Food.", style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it.filter { c -> c.isDigit() }.take(7) },
                    label = { Text("Monthly Budget Target (₹)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                ObsidianGlassCtaButton(
                    text = "Save",
                    onClick = { budgetInput.toIntOrNull()?.let { hubViewModel.updateMonthlyBudget(it) } }
                )
            }
        }
    }

    // Quick Manual Expense Logger
    LiquidGlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Log Manual Expense", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Travel", "Healthcare", "Food & Events", "Civic & Utilities", "Personal").forEach { cat ->
                    PeriwinkleFilterChip(label = cat, selected = customCategory == cat, onClick = { customCategory = cat })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Item") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = customAmount,
                    onValueChange = { customAmount = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("₹") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.7f)
                )
            }
            ObsidianGlassCtaButton(
                text = "Add to Expense Log",
                icon = Icons.Filled.Add,
                enabled = customTitle.isNotBlank() && (customAmount.toIntOrNull() ?: 0) > 0,
                onClick = {
                    hubViewModel.logExpense(customTitle, customCategory, customAmount.toIntOrNull() ?: 0)
                    customTitle = ""
                    customAmount = ""
                },
                testTagName = "expense_add_btn",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // Auto-Logged Expense Ledger
    LiquidGlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Transaction Ledger (${hubState.expenses.size})", style = MaterialTheme.typography.titleMedium)
            if (hubState.expenses.isEmpty()) {
                Text("No expenses recorded yet. Book a ticket, OP slot, or food platter to see live auto-logging.", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk))
            } else {
                hubState.expenses.forEach { exp ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftSlateSurface,
                        border = BorderStroke(1.dp, CardBorderSlate),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(exp.title, style = MaterialTheme.typography.titleSmall)
                                Text("${exp.category} · ${exp.paymentRef} · ${exp.createdAt}", style = MaterialTheme.typography.labelSmall.copy(color = MutedSlateInk))
                            }
                            Text("-₹${exp.amountInr}", style = MonoCodeStyle.copy(color = CriticalRose, fontWeight = FontWeight.Bold, fontSize = 14.sp))
                        }
                    }
                }
            }
        }
    }
}
