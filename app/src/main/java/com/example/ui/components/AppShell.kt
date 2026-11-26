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
import com.example.data.AppScreen
import com.example.data.MunicipalDepartment
import com.example.ui.theme.*
import com.example.viewmodel.CivicUiState
import kotlinx.coroutines.launch

@Composable
fun CivicAppShell(
    state: CivicUiState,
    onNavigate: (AppScreen) -> Unit,
    onDepartmentFilterClick: (MunicipalDepartment) -> Unit,
    onLoadDemoData: () -> Unit,
    onPrimaryTopCta: () -> Unit,
    onOpenAssistant: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 860.dp

        if (isExpanded) {
            DaylightCanvasBackground {
                Row(modifier = Modifier.fillMaxSize()) {
                    SidebarContent(
                        state = state,
                        onBrandClick = { onNavigate(AppScreen.INTAKE) },
                        onNavigate = onNavigate,
                        onDepartmentClick = onDepartmentFilterClick,
                        modifier = Modifier
                            .width(264.dp)
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                    VerticalDivider(color = CardBorderSlate)
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        topBar = {
                            StickyConsoleTopBar(
                                state = state,
                                showMenuButton = false,
                                onMenuClick = {},
                                onOpenTravel3D = { onNavigate(AppScreen.TRAVEL) },
                                onLoadDemoData = onLoadDemoData,
                                onPrimaryTopCta = onPrimaryTopCta
                            )
                        },
                        floatingActionButton = {
                            FloatingAssistantFab(onClick = onOpenAssistant, compact = false)
                        },
                        content = content
                    )
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = state.currentScreen != AppScreen.TRAVEL,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = DaylightPureWhite,
                        modifier = Modifier.width(276.dp)
                    ) {
                        SidebarContent(
                            state = state,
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
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                DaylightCanvasBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            StickyConsoleTopBar(
                                state = state,
                                showMenuButton = true,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onOpenTravel3D = { onNavigate(AppScreen.TRAVEL) },
                                onLoadDemoData = onLoadDemoData,
                                onPrimaryTopCta = onPrimaryTopCta
                            )
                        },
                        bottomBar = {
                            CompactBottomNavBar(
                                state = state,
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
    }
}

@Composable
private fun StickyConsoleTopBar(
    state: CivicUiState,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit,
    onOpenTravel3D: () -> Unit,
    onLoadDemoData: () -> Unit,
    onPrimaryTopCta: () -> Unit
) {
    Surface(
        color = FrostedCardWhite,
        border = BorderStroke(1.dp, CardBorderSlate),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("mobile_sidebar_toggle")
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open navigation sidebar", tint = DeepSlateInk)
                    }
                }
                Column(modifier = Modifier.padding(start = if (showMenuButton) 0.dp else 8.dp)) {
                    Text(
                        text = "LSG Civic & Mobility",
                        style = MaterialTheme.typography.labelSmall.copy(color = SubtleSlateInk),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.currentScreen.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Direct 1-Tap Travel & 3D Explorer Shortcut in Top Bar
                if (state.currentScreen != AppScreen.TRAVEL) {
                    Surface(
                        onClick = onOpenTravel3D,
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSoftBg,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("top_bar_travel_3d_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = "Open Travel and 3D Explorer",
                                tint = CivicTeal,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "3D Travel",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CivicTeal,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                // 1-Click Load Demo Data Button
                Surface(
                    onClick = onLoadDemoData,
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.demoLoadedActive) EmeraldSoftBg else HighSoftBg,
                    border = BorderStroke(1.dp, if (state.demoLoadedActive) EmeraldBorder else HighBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("load_demo_data_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (state.demoLoadedActive) Icons.Filled.CheckCircle else Icons.Filled.AutoFixHigh,
                            contentDescription = "Load Demo Data",
                            tint = if (state.demoLoadedActive) EmeraldGreen else HighOrange,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (state.demoLoadedActive) "Loaded" else "Demo",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (state.demoLoadedActive) EmeraldGreen else DeepSlateInk,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Contextual Primary Top CTA
                Button(
                    onClick = onPrimaryTopCta,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.currentScreen == AppScreen.INTAKE) SoftSlateSurface else CivicTeal,
                        contentColor = if (state.currentScreen == AppScreen.INTAKE) DeepSlateInk else DaylightPureWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("top_bar_primary_cta")
                ) {
                    Icon(
                        imageVector = if (state.currentScreen == AppScreen.INTAKE) Icons.Filled.Refresh else Icons.Filled.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (state.currentScreen == AppScreen.INTAKE) "Reset" else "Report",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (state.currentScreen == AppScreen.INTAKE) DeepSlateInk else DaylightPureWhite,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarContent(
    state: CivicUiState,
    onBrandClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onDepartmentClick: (MunicipalDepartment) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(FrostedCardWhite)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clickable Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBrandClick)
                .padding(6.dp)
                .testTag("sidebar_brand_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(EmeraldPrimary, CivicTeal, SkyCyanBright))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "CivicTriage Emblem", tint = DaylightPureWhite, modifier = Modifier.size(24.dp))
            }
            Column {
                Text(
                    "CivicTriage LSG",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    "Kerala Smart Mobility & Civic",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = CivicTeal)
                )
            }
        }

        HorizontalDivider(color = DividerSlate)

        // 2. Primary Navigation Tabs (5 items with vibrant pill gradients)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "WORKSPACES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, color = SubtleSlateInk),
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            SidebarNavItem(
                screen = AppScreen.INTAKE,
                icon = Icons.Filled.CameraAlt,
                active = state.currentScreen == AppScreen.INTAKE,
                gradient = listOf(EmeraldPrimary, CivicTeal, SkyCyanBright),
                badgeCount = null,
                onClick = { onNavigate(AppScreen.INTAKE) }
            )
            SidebarNavItem(
                screen = AppScreen.QUEUE,
                icon = Icons.Filled.Dashboard,
                active = state.currentScreen == AppScreen.QUEUE,
                gradient = listOf(SkyCyanBright, SkyBluePrimary, PoliceIndigo),
                badgeCount = state.tickets.size,
                onClick = { onNavigate(AppScreen.QUEUE) }
            )
            SidebarNavItem(
                screen = AppScreen.POLICE,
                icon = Icons.Filled.LocalPolice,
                active = state.currentScreen == AppScreen.POLICE,
                gradient = listOf(PoliceIndigo, PoliceRoyalNavy, SkyBluePrimary),
                badgeCount = state.openPoliceCaseCount.takeIf { it > 0 },
                onClick = { onNavigate(AppScreen.POLICE) }
            )
            SidebarNavItem(
                screen = AppScreen.TRAVEL,
                icon = Icons.Filled.Public,
                active = state.currentScreen == AppScreen.TRAVEL,
                gradient = listOf(EmeraldPrimary, SkyCyanBright, HighAmber),
                badgeCount = state.corridorHazards.size.takeIf { it > 0 },
                onClick = { onNavigate(AppScreen.TRAVEL) }
            )
            SidebarNavItem(
                screen = AppScreen.POLICY,
                icon = Icons.Filled.Gavel,
                active = state.currentScreen == AppScreen.POLICY,
                gradient = listOf(HighAmber, HighOrange, CriticalRose),
                badgeCount = null,
                onClick = { onNavigate(AppScreen.POLICY) }
            )
        }

        HorizontalDivider(color = DividerSlate)

        // 3. Municipal Departments Quick-Filter Section (all 6 departments)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "MUNICIPAL DEPARTMENTS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, color = SubtleSlateInk),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
            MunicipalDepartment.sixMunicipalDepartments.forEach { dept ->
                val count = state.tickets.count { it.department == dept }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDepartmentClick(dept) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("sidebar_dept_${dept.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dept.accentColor)
                        )
                        Text(
                            text = dept.shortName,
                            style = MaterialTheme.typography.bodySmall.copy(color = DeepSlateInk, fontWeight = FontWeight.Medium)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (count > 0) dept.softBg else SoftSlateSurface
                    ) {
                        Text(
                            text = "$count",
                            style = MonoCodeStyle.copy(
                                fontSize = 11.sp,
                                color = if (count > 0) dept.accentColor else SubtleSlateInk
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 4. Sidebar Footer Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SkySoftBg,
            border = BorderStroke(1.dp, SkyBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "K-SMART Triage Standard",
                    style = MaterialTheme.typography.labelLarge.copy(color = PoliceRoyalNavy)
                )
                Text(
                    "Multimodal visual cross-check & 3D regional mobility for Kerala Local Self-Governments.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk, lineHeight = 16.sp)
                )
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    screen: AppScreen,
    icon: ImageVector,
    active: Boolean,
    gradient: List<Color>,
    badgeCount: Int?,
    onClick: () -> Unit
) {
    val mod = if (active) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(gradient))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    }

    Row(
        modifier = mod.testTag("sidebar_nav_${screen.routeId}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = screen.title,
                tint = if (active) DaylightPureWhite else MutedSlateInk,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = screen.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (active) DaylightPureWhite else DeepSlateInk,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
            )
        }
        if (badgeCount != null) {
            Surface(
                shape = CircleShape,
                color = if (active) DaylightPureWhite.copy(alpha = 0.25f) else SoftSlateSurface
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

@Composable
private fun CompactBottomNavBar(
    state: CivicUiState,
    onNavigate: (AppScreen) -> Unit
) {
    NavigationBar(
        containerColor = FrostedCardWhite,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        val navItems = listOf(
            Triple(AppScreen.INTAKE, Icons.Filled.CameraAlt, null),
            Triple(AppScreen.QUEUE, Icons.Filled.Dashboard, state.tickets.size),
            Triple(AppScreen.POLICE, Icons.Filled.LocalPolice, state.openPoliceCaseCount.takeIf { it > 0 }),
            Triple(AppScreen.TRAVEL, Icons.Filled.Public, state.corridorHazards.size.takeIf { it > 0 }),
            Triple(AppScreen.POLICY, Icons.Filled.Gavel, null)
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
                                Badge(
                                    containerColor = if (screen == AppScreen.POLICE) PoliceIndigo else if (screen == AppScreen.TRAVEL) CriticalRose else SkyBluePrimary
                                ) { Text("$badge") }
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
                    selectedIconColor = CivicTeal,
                    selectedTextColor = CivicTeal,
                    indicatorColor = EmeraldSoftBg,
                    unselectedIconColor = SubtleSlateInk,
                    unselectedTextColor = SubtleSlateInk
                )
            )
        }
    }
}
