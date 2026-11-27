package com.example.ui.components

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.CivicUiState
import com.example.viewmodel.SpatialHubUiState
import kotlinx.coroutines.launch

/**
 * Spatial Liquid Glass Shell with a 100% Hidden Collapsible Slide-Out Navigation Drawer
 * (ModalNavigationDrawer) so every screen enjoys full-width edge-to-edge canvas.
 */
@Composable
fun CivicAppShell(
    state: CivicUiState,
    hubState: SpatialHubUiState,
    onNavigate: (AppScreen) -> Unit,
    onDepartmentFilterClick: (MunicipalDepartment) -> Unit,
    onLoadDemoData: () -> Unit,
    onPrimaryTopCta: () -> Unit,
    onOpenAssistant: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSwitchOrSignOut: () -> Unit,
    onCheckForUpdates: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = state.currentScreen != AppScreen.TRAVEL,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = CivicSurfaceElevated.copy(alpha = 0.96f),
                drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier
                    .width(304.dp)
                    .border(
                        BorderStroke(1.dp, CardBorderSlate),
                        RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
                    )
            ) {
                SlideOutDrawerContent(
                    state = state,
                    hubState = hubState,
                    onBrandClick = {
                        onNavigate(AppScreen.INTAKE)
                        scope.launch { drawerState.close() }
                    },
                    onNavigate = { screen ->
                        onNavigate(screen)
                        scope.launch { drawerState.close() }
                    },
                    onDepartmentClick = { dept ->
                        onDepartmentFilterClick(dept)
                        scope.launch { drawerState.close() }
                    },
                    onSelectThemeMode = onSelectThemeMode,
                    onLoadDemoData = {
                        onLoadDemoData()
                        scope.launch { drawerState.close() }
                    },
                    onSwitchOrSignOut = {
                        scope.launch { drawerState.close() }
                        onSwitchOrSignOut()
                    },
                    onCheckForUpdates = {
                        scope.launch { drawerState.close() }
                        onCheckForUpdates()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    ) {
        DaylightCanvasBackground {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    LiquidGlassTopBar(
                        state = state,
                        hubState = hubState,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onOpenTravel3D = { onNavigate(AppScreen.TRAVEL) },
                        onToggleTheme = onToggleTheme,
                        onPrimaryTopCta = onPrimaryTopCta
                    )
                },
                bottomBar = {
                    SpatialCompactBottomBar(
                        state = state,
                        hubState = hubState,
                        onNavigate = onNavigate
                    )
                },
                floatingActionButton = {
                    FloatingAssistantFab(onClick = onOpenAssistant, compact = true)
                },
                content = content
            )
        }
    }
}

@Composable
private fun LiquidGlassTopBar(
    state: CivicUiState,
    hubState: SpatialHubUiState,
    onMenuClick: () -> Unit,
    onOpenTravel3D: () -> Unit,
    onToggleTheme: () -> Unit,
    onPrimaryTopCta: () -> Unit
) {
    val isDark = state.themeMode == AppThemeMode.DARK
    val districtLabel = hubState.activeUser?.homeDistrict?.substringBefore(",") ?: "Pathanamthitta"

    Surface(
        color = FrostedCardWhite,
        border = BorderStroke(1.dp, CardBorderSlate),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 58.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mobile_sidebar_toggle")
                ) {
                    Icon(
                        Icons.Filled.Menu,
                        contentDescription = "Open slide-out navigation drawer",
                        tint = DeepSlateInk
                    )
                }
                Column(modifier = Modifier.padding(end = 6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PeriwinkleBorder)
                        )
                        Text(
                            text = "${state.currentScreen.group} · $districtLabel",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PeriwinkleInk,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = state.currentScreen.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Persistent Light / Dark Theme Toggle Pill
                Surface(
                    onClick = onToggleTheme,
                    shape = RoundedCornerShape(999.dp),
                    color = if (isDark) PeriwinkleSoftBg else SoftSlateSurface,
                    border = BorderStroke(1.dp, if (isDark) PeriwinkleBorder else CardBorderSlate),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("top_bar_theme_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = if (isDark) PeriwinklePrimary else HighAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isDark) "Dark" else "Light",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DeepSlateInk,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Quick 3D Travel Shortcut (preserved for instant access & tests)
                if (state.currentScreen != AppScreen.TRAVEL) {
                    Surface(
                        onClick = onOpenTravel3D,
                        shape = RoundedCornerShape(999.dp),
                        color = PeriwinkleSoftBg,
                        border = BorderStroke(1.dp, PeriwinkleBorder.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("top_bar_travel_3d_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = "Open Travel Explorer",
                                tint = PeriwinkleInk,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Travel",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PeriwinkleInk,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Contextual Primary CTA Pill
                Surface(
                    onClick = onPrimaryTopCta,
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianCtaContainer,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("top_bar_primary_cta")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (state.currentScreen == AppScreen.INTAKE) Icons.Filled.Refresh else Icons.Filled.AddCircle,
                            contentDescription = null,
                            tint = ObsidianCtaContent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (state.currentScreen == AppScreen.INTAKE) "New" else "Report",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ObsidianCtaContent,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideOutDrawerContent(
    state: CivicUiState,
    hubState: SpatialHubUiState,
    onBrandClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onDepartmentClick: (MunicipalDepartment) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onLoadDemoData: () -> Unit,
    onSwitchOrSignOut: () -> Unit,
    onCheckForUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUser = hubState.activeUser

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Brand Emblem
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onBrandClick)
                .padding(6.dp)
                .testTag("sidebar_brand_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(PeriwinklePrimary, PeriwinkleBorder, CivicTeal))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "CivicTriage Emblem", tint = DaylightPureWhite, modifier = Modifier.size(22.dp))
            }
            Column {
                Text("CivicTriage LSG", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                Text("Spatial Civic & Local Life OS", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = PeriwinkleInk))
            }
        }

        // 2. Active User Profile Card + Switch Account / Sign Out
        LiquidGlassCard(
            cornerRadius = 18.dp,
            isHighlighted = true,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(PeriwinklePrimary, PeriwinkleBorder))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (activeUser?.fullName ?: "GU").take(2).uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(color = DaylightPureWhite, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeUser?.fullName ?: "Demo Citizen",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeUser?.homeDistrict ?: "Pathanamthitta, Kerala",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = hubState.cloudSyncStatus,
                        accent = PeriwinkleInk,
                        bg = PeriwinkleSoftBg
                    )
                    TextButton(
                        onClick = onSwitchOrSignOut,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("drawer_switch_account_btn")
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp), tint = PeriwinkleInk)
                        Spacer(Modifier.width(4.dp))
                        Text("Switch / Sign Out", fontSize = 11.sp, color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Grouped Navigation: Civic & Governance
        DrawerGroupHeader("CIVIC & GOVERNANCE")
        DrawerNavItem(AppScreen.INTAKE, Icons.Filled.CameraAlt, state.currentScreen == AppScreen.INTAKE, null) { onNavigate(AppScreen.INTAKE) }
        DrawerNavItem(AppScreen.QUEUE, Icons.Filled.Dashboard, state.currentScreen == AppScreen.QUEUE, state.tickets.size) { onNavigate(AppScreen.QUEUE) }
        DrawerNavItem(AppScreen.POLICE, Icons.Filled.LocalPolice, state.currentScreen == AppScreen.POLICE, state.openPoliceCaseCount.takeIf { it > 0 }) { onNavigate(AppScreen.POLICE) }
        DrawerNavItem(AppScreen.KSMART, Icons.Filled.AccountBalance, state.currentScreen == AppScreen.KSMART, hubState.ksmartRequests.size.takeIf { it > 0 }) { onNavigate(AppScreen.KSMART) }
        DrawerNavItem(AppScreen.POLICY, Icons.Filled.Gavel, state.currentScreen == AppScreen.POLICY, null) { onNavigate(AppScreen.POLICY) }

        HorizontalDivider(color = DividerSlate)

        // 4. Grouped Navigation: Mobility & Local Life Hubs
        DrawerGroupHeader("MOBILITY & LOCAL LIFE HUBS")
        DrawerNavItem(AppScreen.TRAVEL, Icons.Filled.FlightTakeoff, state.currentScreen == AppScreen.TRAVEL, state.bookedTickets.size.takeIf { it > 0 }) { onNavigate(AppScreen.TRAVEL) }
        DrawerNavItem(AppScreen.HEALTHCARE, Icons.Filled.LocalHospital, state.currentScreen == AppScreen.HEALTHCARE, hubState.appointments.size.takeIf { it > 0 }) { onNavigate(AppScreen.HEALTHCARE) }
        DrawerNavItem(AppScreen.EDUCATION, Icons.Filled.School, state.currentScreen == AppScreen.EDUCATION, (hubState.studyPlans.size + hubState.jobApplications.size).takeIf { it > 0 }) { onNavigate(AppScreen.EDUCATION) }
        DrawerNavItem(AppScreen.LIFESTYLE, Icons.Filled.Restaurant, state.currentScreen == AppScreen.LIFESTYLE, hubState.foodOrders.size.takeIf { it > 0 }) { onNavigate(AppScreen.LIFESTYLE) }

        HorizontalDivider(color = DividerSlate)

        // 5. Light / Dark Mode Switcher
        DrawerGroupHeader("APPEARANCE")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemeMode.entries.forEach { mode ->
                PeriwinkleFilterChip(
                    label = mode.label,
                    selected = state.themeMode == mode,
                    onClick = { onSelectThemeMode(mode) },
                    icon = if (mode == AppThemeMode.DEFAULT) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    testTagName = "theme_option_${mode.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Utilities: Load Demo Data & Check for App Updates
        DrawerGroupHeader("TOOLS & UPDATES")
        Surface(
            onClick = onLoadDemoData,
            shape = RoundedCornerShape(14.dp),
            color = HighSoftBg,
            border = BorderStroke(1.dp, HighBorder),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .testTag("load_demo_data_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HighOrange, modifier = Modifier.size(18.dp))
                Text("✨ Load Demo Data (All Hubs)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        Surface(
            onClick = onCheckForUpdates,
            shape = RoundedCornerShape(14.dp),
            color = SoftSlateSurface,
            border = BorderStroke(1.dp, CardBorderSlate),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .testTag("drawer_check_updates_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = PeriwinkleInk, modifier = Modifier.size(18.dp))
                Text("Check for App Updates", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Compact Municipal Dept quick-filter
        DrawerGroupHeader("LSG DEPARTMENTS")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MunicipalDepartment.sixMunicipalDepartments.forEach { dept ->
                val count = state.tickets.count { it.department == dept }
                AssistChip(
                    onClick = { onDepartmentClick(dept) },
                    label = { Text("${dept.shortName} ($count)", fontSize = 11.sp) }
                )
            }
        }
    }
}

@Composable
private fun DrawerGroupHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, color = SubtleSlateInk, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun DrawerNavItem(
    screen: AppScreen,
    icon: ImageVector,
    active: Boolean,
    badgeCount: Int?,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 46.dp)
            .clip(shape)
            .then(
                if (active) {
                    Modifier
                        .background(PeriwinkleAuraBrush)
                        .border(BorderStroke(1.5.dp, PeriwinkleBorder), shape)
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("sidebar_nav_${screen.routeId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PeriwinkleBorder)
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = screen.title,
                    tint = if (active) PeriwinkleInk else MutedSlateInk,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = screen.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (active) PeriwinkleInk else DeepSlateInk,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount != null) {
                Surface(
                    shape = CircleShape,
                    color = if (active) PeriwinkleBorder else SoftSlateSurface
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MonoCodeStyle.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) DaylightPureWhite else DeepSlateInk
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpatialCompactBottomBar(
    state: CivicUiState,
    hubState: SpatialHubUiState,
    onNavigate: (AppScreen) -> Unit
) {
    NavigationBar(
        containerColor = FrostedCardWhite,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        val navItems = listOf(
            Triple(AppScreen.INTAKE, Icons.Filled.CameraAlt, state.tickets.size.takeIf { it > 0 }),
            Triple(AppScreen.TRAVEL, Icons.Filled.FlightTakeoff, state.bookedTickets.size.takeIf { it > 0 }),
            Triple(AppScreen.HEALTHCARE, Icons.Filled.LocalHospital, hubState.appointments.size.takeIf { it > 0 }),
            Triple(AppScreen.EDUCATION, Icons.Filled.School, null),
            Triple(AppScreen.LIFESTYLE, Icons.Filled.Restaurant, hubState.foodOrders.size.takeIf { it > 0 })
        )
        navItems.forEach { (screen, icon, badge) ->
            val selected = state.currentScreen == screen
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(screen) },
                modifier = Modifier.testTag("bottom_nav_${screen.routeId}"),
                icon = {
                    BadgedBox(
                        badge = {
                            if (badge != null) {
                                Badge(containerColor = PeriwinkleBorder, contentColor = DaylightPureWhite) {
                                    Text("$badge")
                                }
                            }
                        }
                    ) {
                        Icon(icon, contentDescription = screen.title)
                    }
                },
                label = {
                    Text(
                        screen.shortTitle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontFamily = PublicSansFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PeriwinkleInk,
                    selectedTextColor = PeriwinkleInk,
                    indicatorColor = PeriwinkleSoftBg,
                    unselectedIconColor = SubtleSlateInk,
                    unselectedTextColor = SubtleSlateInk
                )
            )
        }
    }
}
