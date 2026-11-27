package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DaylightCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(DaylightSkyWash, CivicCanvasCenter, DaylightEmeraldWash),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 1800f)
                )
            ),
        content = content
    )
}

@Composable
fun FrostedCivicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = CardBorderSlate,
    containerColor: Color = FrostedCardWhite,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = Color(0x140F172A),
                spotColor = Color(0x1A0F172A)
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

data class HelplineItem(
    val number: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val softBg: Color,
    val border: Color,
    val icon: ImageVector
)

val keralaEmergencyHelplines: List<HelplineItem>
    get() = listOf(
        HelplineItem("112", "Police / ERSS", "24x7 Emergency", CriticalRose, CriticalSoftBg, CriticalBorder, Icons.Filled.LocalPolice),
        HelplineItem("1930", "Cyber Fraud", "National Helpline", PoliceIndigo, PoliceSoftBg, PoliceBorder, Icons.Filled.Security),
        HelplineItem("1912", "KSEB Power", "Live Wire Faults", HighAmber, HighSoftBg, HighBorder, Icons.Filled.Bolt),
        HelplineItem("1916", "KWA Water", "Burst Pipes", SkyBluePrimary, SkySoftBg, SkyBorder, Icons.Filled.WaterDrop),
        HelplineItem("1077", "Disaster Room", "District Control", EmeraldPrimary, EmeraldSoftBg, EmeraldBorder, Icons.Filled.Campaign)
    )

fun dialHelpline(context: Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

fun openExternalUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

@Composable
fun EmergencyHelplineStrip(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (compact) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            keralaEmergencyHelplines.forEach { item ->
                Surface(
                    onClick = { dialHelpline(context, item.number) },
                    shape = RoundedCornerShape(10.dp),
                    color = item.softBg,
                    border = BorderStroke(1.dp, item.border),
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .testTag("helpline_compact_${item.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(item.icon, contentDescription = item.title, tint = item.accent, modifier = Modifier.size(14.dp))
                        Text(
                            text = item.number,
                            style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold, color = item.accent)
                        )
                        Text(
                            text = item.title.substringBefore(" "),
                            style = MaterialTheme.typography.labelMedium.copy(color = DeepSlateInk),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = CriticalRose, modifier = Modifier.size(15.dp))
                Text(
                    "Kerala 24x7 Emergency & Civic Helplines — Tap to Direct Dial",
                    style = MaterialTheme.typography.labelMedium.copy(color = MutedSlateInk)
                )
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 660.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        keralaEmergencyHelplines.forEach { item ->
                            HelplineCard(item = item, modifier = Modifier.weight(1f)) {
                                dialHelpline(context, item.number)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        keralaEmergencyHelplines.forEach { item ->
                            HelplineCard(item = item, modifier = Modifier.width(142.dp)) {
                                dialHelpline(context, item.number)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelplineCard(
    item: HelplineItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = item.softBg,
        border = BorderStroke(1.dp, item.border),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .testTag("helpline_card_${item.number}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(item.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = item.title, tint = item.accent, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.number,
                    style = MonoCodeStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = item.accent)
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, color = DeepSlateInk),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun VoiceInputControl(
    onFinalTranscript: (String) -> Unit,
    compact: Boolean = false,
    testTagPrefix: String = "voice",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSupported = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    if (!isSupported) return

    var isMalayalam by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var interimText by remember { mutableStateOf("") }
    var speechError by remember { mutableStateOf<String?>(null) }

    val recognizer = remember(context) { SpeechRecognizer.createSpeechRecognizer(context) }

    fun startSpeech() {
        speechError = null
        interimText = ""
        val lang = if (isMalayalam) "ml-IN" else "en-IN"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            isListening = true
            recognizer.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            speechError = "Voice input unavailable"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeech() else speechError = "Microphone permission denied"
    }

    DisposableEffect(recognizer) {
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                if (error != SpeechRecognizer.ERROR_CLIENT) {
                    speechError = "Tap mic to try again"
                }
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) onFinalTranscript(text)
                interimText = ""
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) interimText = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            try {
                recognizer.cancel()
                recognizer.destroy()
            } catch (_: Exception) {
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    val micBg by animateColorAsState(
        targetValue = if (isListening) CriticalRose.copy(alpha = pulseAlpha) else SkySoftBg,
        label = "micBg"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Language Toggle Pill (en-IN / ml-IN)
            Surface(
                onClick = { isMalayalam = !isMalayalam },
                shape = RoundedCornerShape(20.dp),
                color = if (isMalayalam) EmeraldSoftBg else SoftSlateSurface,
                border = BorderStroke(1.dp, if (isMalayalam) EmeraldBorder else CardBorderSlate),
                modifier = Modifier
                    .defaultMinSize(minHeight = if (compact) 36.dp else 40.dp)
                    .testTag("${testTagPrefix}_lang_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Translate,
                        contentDescription = "Toggle speech language",
                        tint = if (isMalayalam) CivicTeal else MutedSlateInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isMalayalam) "മലയാളം (ml-IN)" else "EN (en-IN)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isMalayalam) CivicTeal else DeepSlateInk
                        )
                    )
                }
            }

            // Mic Action Button
            Surface(
                onClick = {
                    if (isListening) {
                        recognizer.stopListening()
                        isListening = false
                    } else {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) startSpeech() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                shape = RoundedCornerShape(20.dp),
                color = micBg,
                border = BorderStroke(1.dp, if (isListening) CriticalRose else SkyBorder),
                modifier = Modifier
                    .defaultMinSize(minHeight = if (compact) 36.dp else 40.dp)
                    .testTag("${testTagPrefix}_mic_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = if (isListening) "Stop voice dictation" else "Start voice dictation",
                        tint = if (isListening) DaylightPureWhite else SkyBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    if (!compact) {
                        Text(
                            text = if (isListening) "Listening..." else "Speak",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.sp,
                                color = if (isListening) DaylightPureWhite else SkyBluePrimary
                            )
                        )
                    }
                }
            }
        }
        if (interimText.isNotBlank()) {
            Text(
                text = "Live transcript: \"$interimText\"",
                style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                maxLines = 2
            )
        } else if (speechError != null) {
            Text(
                text = speechError!!,
                style = MaterialTheme.typography.bodySmall.copy(color = SubtleSlateInk)
            )
        }
    }
}

@Composable
fun SeverityMeterBar(
    score: Int,
    band: String,
    modifier: Modifier = Modifier
) {
    val activeColor = severityColorFor(score)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visual Severity", style = MaterialTheme.typography.labelMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$score/10",
                    style = MonoCodeStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = activeColor)
                )
                StatusPill(label = band, accent = activeColor, bg = activeColor.copy(alpha = 0.12f))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (segment in 1..10) {
                val filled = segment <= score
                val segColor = if (filled) severityColorFor(segment) else DividerSlate
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(segColor)
                )
            }
        }
    }
}

fun severityColorFor(score: Int): Color = when {
    score <= 0 -> BookedSlate
    score >= 9 -> CriticalRose
    score >= 7 -> HighOrange
    score >= 4 -> SkyBluePrimary
    else -> EmeraldPrimary
}

fun workflowStatusColors(status: WorkflowStatus): Pair<Color, Color> = when (status) {
    WorkflowStatus.TRIAGED -> HighAmber to HighSoftBg
    WorkflowStatus.DISPATCHED -> SkyBluePrimary to SkySoftBg
    WorkflowStatus.RESOLVED -> EmeraldGreen to EmeraldSoftBg
    WorkflowStatus.REJECTED -> BookedSlate to BookedSoftBg
}

@Composable
fun DepartmentBadge(dept: MunicipalDepartment, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = dept.softBg,
        border = BorderStroke(1.dp, dept.accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dept.accentColor)
            )
            Text(
                text = dept.shortName,
                style = MaterialTheme.typography.labelMedium.copy(color = dept.accentColor),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    accent: Color,
    bg: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = accent),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CivicPhotoThumbnail(
    keyOrUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(keyOrUri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(keyOrUri) {
        bitmap = withContext(Dispatchers.IO) {
            ScenarioImageGenerator.resolveBitmap(context, keyOrUri)
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(SoftSlateSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Image, contentDescription = contentDescription, tint = DisabledSlate)
        }
    }
}

@Composable
fun QrVerificationCode(
    seedText: String,
    modifier: Modifier = Modifier
) {
    val matrix = remember(seedText) { QrMatrixGenerator.generate21x21(seedText) }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = DaylightPureWhite,
        border = BorderStroke(1.dp, CardBorderSlate)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
        ) {
            val n = matrix.size
            val cellW = size.width / n
            val cellH = size.height / n
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = StaticDarkSlate,
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}
