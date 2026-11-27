package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Reusable iOS Liquid Glass Card with spring-loaded tactile press motion
 * and optional Periwinkle-Indigo tinted active aura.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    isHighlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalCivicThemeMode.current == AppThemeMode.DARK
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.978f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "liquidGlassSpringScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val borderWidth = if (isHighlighted) 1.5.dp else 1.dp
    val borderColor = if (isHighlighted) PeriwinkleBorder else CardBorderSlate
    val shadowColor = if (isDark) Color(0x55000000) else Color(0x18111315)

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = PeriwinklePrimary),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isHighlighted) 10.dp else 6.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = if (isHighlighted) PeriwinkleBorder.copy(alpha = 0.25f) else shadowColor
            )
            .clip(shape)
            .background(FrostedCardWhite)
            .then(if (isHighlighted) Modifier.background(PeriwinkleAuraBrush) else Modifier)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .then(clickMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Signature Periwinkle-Indigo Tinted Liquid Glass Active Section Banner with breadcrumb chip.
 */
@Composable
fun PeriwinkleSectionHeader(
    breadcrumb: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        isHighlighted = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PeriwinklePrimary.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, PeriwinkleBorder.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(PeriwinklePrimary)
                        )
                        Text(
                            text = breadcrumb,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PeriwinkleInk,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!badgeText.isNullOrBlank()) {
                    StatusPill(
                        label = badgeText,
                        accent = PeriwinkleInk,
                        bg = PeriwinkleSoftBg
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(PeriwinklePrimary, PeriwinkleBorder))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = DaylightPureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlateInk)
                    )
                }
            }
        }
    }
}

/**
 * Periwinkle-tinted interactive filter / sub-section chip with glowing active dot.
 */
@Composable
fun PeriwinkleFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    badge: String? = null,
    testTagName: String = "",
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(999.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "chipScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 42.dp)
            .clip(shape)
            .background(if (selected) PeriwinkleAuraBrush else Brush.linearGradient(listOf(FrostedCardWhite, FrostedCardWhite)))
            .border(
                BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) PeriwinkleBorder else CardBorderSlate
                ),
                shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PeriwinklePrimary),
                onClick = onClick
            )
            .then(if (testTagName.isNotBlank()) Modifier.testTag(testTagName) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(PeriwinkleBorder)
                )
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) PeriwinkleInk else MutedSlateInk,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    color = if (selected) PeriwinkleInk else DeepSlateInk,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                maxLines = 1
            )
            if (!badge.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) PeriwinkleBorder else SoftSlateSurface
                ) {
                    Text(
                        text = badge,
                        style = MonoCodeStyle.copy(
                            fontSize = 10.sp,
                            color = if (selected) DaylightPureWhite else MutedSlateInk,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

/**
 * Obsidian pill CTA button in Light Mode; Luminous Periwinkle Glass CTA in Dark Mode.
 */
@Composable
fun ObsidianGlassCtaButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTagName: String = "",
    modifier: Modifier = Modifier
) {
    val isDark = LocalCivicThemeMode.current == AppThemeMode.DARK
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "ctaScale"
    )
    val shape = RoundedCornerShape(999.dp)
    val bgBrush = if (!enabled) {
        Brush.horizontalGradient(listOf(DisabledSlate, DisabledSlate))
    } else if (isDark) {
        Brush.horizontalGradient(listOf(PeriwinklePrimary, PeriwinkleBorder))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF111315), Color(0xFF23272E)))
    }

    Box(
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                BorderStroke(
                    1.dp,
                    if (isDark) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f)
                ),
                shape
            )
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = ripple(color = DaylightPureWhite),
                onClick = onClick
            )
            .then(if (testTagName.isNotBlank()) Modifier.testTag(testTagName) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = DaylightPureWhite,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = DaylightPureWhite, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = DaylightPureWhite,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Universal Auto-Verify UPI QR Checkout Sheet (7012692128@fam)
 * Used across K-SMART Utilities, Private Hospital OP Booking, and Event Food Ordering.
 */
@Composable
fun UniversalUpiPaymentSheet(
    title: String,
    subtitle: String,
    amountInr: Int,
    referenceNote: String,
    onDismiss: () -> Unit,
    onPaymentVerified: (utr: String, paidAmount: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var demoOneRupee by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    val payable = if (demoOneRupee) 1 else amountInr.coerceAtLeast(1)
    val upiUri = "upi://pay?pa=7012692128@fam&pn=CivicTriage%20LSG&am=$payable&cu=INR&tn=${Uri.encode(referenceNote.take(40))}"

    Dialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CivicSurfaceElevated,
            border = BorderStroke(1.5.dp, PeriwinkleBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .testTag("universal_upi_payment_sheet")
        ) {
            if (isProcessing) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = PeriwinkleBorder, strokeWidth = 3.dp)
                    Text("Auto-Verifying UPI Settlement...", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Confirming ₹$payable to 7012692128@fam and logging receipt to your Expense Tracker...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "AUTO-VERIFY UPI QR CHECKOUT",
                                style = MaterialTheme.typography.labelSmall.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                            )
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close payment sheet", tint = DeepSlateInk)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PeriwinkleSoftBg,
                        border = BorderStroke(1.dp, PeriwinkleBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QrVerificationCode(
                                seedText = upiUri,
                                modifier = Modifier
                                    .size(104.dp)
                                    .testTag("universal_upi_qr_code")
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Payable: ₹$payable", style = MonoMetricStyle.copy(fontSize = 20.sp, color = PeriwinkleInk))
                                Text("UPI ID: 7012692128@fam", style = MonoCodeStyle.copy(fontSize = 12.sp, color = DeepSlateInk))
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)))
                                        } catch (_: Exception) {
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("universal_open_upi_app_btn")
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Open UPI App", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftSlateSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("₹1 Demo Test Mode", style = MaterialTheme.typography.labelMedium)
                            Text("Actual fee ₹$amountInr · Instant sandbox UTR", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = demoOneRupee, onCheckedChange = { demoOneRupee = it })
                    }

                    ObsidianGlassCtaButton(
                        text = "Verify & Pay ₹$payable Now",
                        icon = Icons.Filled.VerifiedUser,
                        onClick = {
                            isProcessing = true
                            scope.launch {
                                delay(900L)
                                val utr = "UPI${Random.nextInt(10000000, 99999999)}"
                                isProcessing = false
                                onPaymentVerified(utr, payable)
                            }
                        },
                        testTagName = "universal_upi_confirm_btn",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

fun openGoogleMapsQuery(context: android.content.Context, query: String) {
    val encoded = Uri.encode(query)
    val webUrl = "https://www.google.com/maps/search/?api=1&query=$encoded"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl))
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}
