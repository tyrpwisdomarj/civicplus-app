package com.example.ui.components

import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppScreen
import com.example.data.ChatMessage
import com.example.ui.theme.*
import com.example.viewmodel.CivicUiState
import com.example.viewmodel.SpatialHubUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingAiAssistantSheet(
    state: CivicUiState,
    hubState: SpatialHubUiState,
    onDismiss: () -> Unit,
    onSendMessage: (message: String, photoUri: String, photoLabel: String) -> Unit,
    onNavigateFromCopilot: (AppScreen) -> Unit,
    onToggleTts: (Boolean) -> Unit
) {
    if (!state.isAssistantOpen) return

    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf("") }
    var attachedLabel by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Android TextToSpeech for spoken replies when TTS toggle is enabled
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("en", "IN")
                ttsEngine = engine
            }
        }
        onDispose {
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    val lastMsg = hubState.copilotMessages.lastOrNull()
    var lastSpokenId by remember { mutableStateOf("") }
    LaunchedEffect(lastMsg?.id, lastMsg?.isStreaming, hubState.copilotTtsEnabled) {
        if (hubState.copilotTtsEnabled && lastMsg != null && !lastMsg.isUser && !lastMsg.isStreaming && lastMsg.id != lastSpokenId) {
            lastSpokenId = lastMsg.id
            ttsEngine?.speak(lastMsg.text.take(400), TextToSpeech.QUEUE_FLUSH, null, lastMsg.id)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachedUri = uri.toString()
            attachedLabel = "Attached Photo"
        }
    }

    LaunchedEffect(hubState.copilotMessages.size, lastMsg?.text?.length) {
        if (hubState.copilotMessages.isNotEmpty()) {
            listState.animateScrollToItem(hubState.copilotMessages.lastIndex)
        }
    }

    val slashCommands = listOf(
        "/triage" to "Analyze hazard",
        "/public-service" to "K-SMART docs",
        "/fly" to "Flights & trains",
        "/health" to "Hospitals & OP",
        "/jobs" to "PSC & IT jobs",
        "/event" to "Plan meetup",
        "/expense" to "Budget check",
        "/study" to "Study plan"
    )
    val recordMentions = listOf("@Tickets", "@Budget", "@Bookings", "@Appointments", "@Jobs")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CivicSurfaceElevated,
        dragHandle = { BottomSheetDefaults.DragHandle(color = PeriwinkleBorder) },
        modifier = Modifier.testTag("ai_assistant_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Periwinkle Liquid Glass Co-Pilot Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(PeriwinkleBorder, PeriwinklePrimary, CivicTeal)))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DaylightPureWhite.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DaylightPureWhite)
                        }
                        Column {
                            Text(
                                "Agentic Spatial AI Co-Pilot",
                                style = MaterialTheme.typography.titleMedium.copy(color = DaylightPureWhite, fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                "${hubState.activeUser?.fullName?.substringBefore(" ") ?: "Citizen"} · ₹${hubState.totalSpentInr} spent · ${state.tickets.size} tickets · ${hubState.appointments.size} OP slips",
                                style = MaterialTheme.typography.bodySmall.copy(color = DaylightPureWhite.copy(alpha = 0.9f))
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val next = !hubState.copilotTtsEnabled
                                if (!next) ttsEngine?.stop()
                                onToggleTts(next)
                            },
                            modifier = Modifier.testTag("copilot_tts_toggle")
                        ) {
                            Icon(
                                imageVector = if (hubState.copilotTtsEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                contentDescription = "Toggle spoken TTS replies",
                                tint = DaylightPureWhite
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("assistant_close_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close AI Co-Pilot", tint = DaylightPureWhite)
                        }
                    }
                }
                EmergencyHelplineStrip(compact = true)
            }

            // Slash Command Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slashCommands.forEach { (cmd, hint) ->
                    Surface(
                        onClick = { input = "$cmd $hint: " },
                        shape = RoundedCornerShape(999.dp),
                        color = PeriwinkleSoftBg,
                        border = BorderStroke(1.dp, PeriwinkleBorder.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("slash_cmd_${cmd.removePrefix("/")}")
                    ) {
                        Text(
                            text = cmd,
                            style = MonoCodeStyle.copy(fontSize = 11.sp, color = PeriwinkleInk, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // @ Live Record Mentions Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recordMentions.forEach { mention ->
                    AssistChip(
                        onClick = {
                            val sep = if (input.isBlank() || input.endsWith(" ")) "" else " "
                            input = "$input$sep$mention "
                        },
                        label = { Text(mention, style = MonoCodeStyle.copy(fontSize = 11.sp, color = CivicTeal)) },
                        modifier = Modifier.testTag("mention_${mention.removePrefix("@").lowercase()}")
                    )
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(hubState.copilotMessages, key = { it.id }) { msg ->
                    CoPilotBubble(
                        message = msg,
                        onActionNavigate = { screen ->
                            onDismiss()
                            onNavigateFromCopilot(screen)
                        }
                    )
                }
            }

            if (hubState.copilotError != null) {
                Surface(
                    color = CriticalSoftBg,
                    border = BorderStroke(1.dp, CriticalBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = hubState.copilotError,
                        style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            HorizontalDivider(color = DividerSlate)

            // Input Row with Voice (en-IN/ml-IN), Photo Picker, and Send
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VoiceInputControl(
                        compact = true,
                        testTagPrefix = "assistant_voice",
                        onFinalTranscript = { spoken ->
                            val sep = if (input.isBlank() || input.endsWith(" ")) "" else " "
                            input = "$input$sep$spoken"
                        }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (attachedLabel.isNotBlank()) {
                            AssistChip(
                                onClick = { attachedUri = ""; attachedLabel = "" },
                                label = { Text("Photo ✓", fontSize = 11.sp) },
                                trailingIcon = { Icon(Icons.Filled.Close, contentDescription = "Remove photo", modifier = Modifier.size(14.dp)) }
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("copilot_attach_photo_btn")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Attach photo", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Photo", fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Type /health, @Budget, or ask anything...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assistant_input_field"),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 3
                    )
                    FilledIconButton(
                        onClick = {
                            val toSend = input.trim()
                            if (toSend.isNotBlank()) {
                                onSendMessage(toSend, attachedUri, attachedLabel)
                                input = ""
                                attachedUri = ""
                                attachedLabel = ""
                            }
                        },
                        enabled = input.isNotBlank() && !hubState.isCopilotStreaming,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PeriwinkleBorder),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("assistant_send_button")
                    ) {
                        if (hubState.isCopilotStreaming) {
                            CircularProgressIndicator(
                                color = DaylightPureWhite,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = DaylightPureWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoPilotBubble(
    message: ChatMessage,
    onActionNavigate: (AppScreen) -> Unit
) {
    val align = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleBg = if (message.isUser) ObsidianCtaContainer else SoftSlateSurface
    val textColor = if (message.isUser) ObsidianCtaContent else DeepSlateInk

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            color = bubbleBg,
            border = if (!message.isUser) BorderStroke(1.dp, CardBorderSlate) else null,
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (message.attachedPhotoLabel.isNotBlank()) {
                    StatusPill("📷 ${message.attachedPhotoLabel}", DaylightPureWhite, DaylightPureWhite.copy(alpha = 0.2f))
                }
                Text(
                    text = message.text.ifBlank { if (message.isStreaming) "Querying your isolated spatial vault..." else "" },
                    style = MaterialTheme.typography.bodyMedium.copy(color = textColor, lineHeight = 20.sp)
                )
                if (message.actionScreen != null && message.actionLabel.isNotBlank()) {
                    Surface(
                        onClick = { onActionNavigate(message.actionScreen) },
                        shape = RoundedCornerShape(999.dp),
                        color = PeriwinkleSoftBg,
                        border = BorderStroke(1.dp, PeriwinkleBorder),
                        modifier = Modifier.testTag("copilot_action_${message.actionScreen.routeId}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = PeriwinkleInk, modifier = Modifier.size(14.dp))
                            Text(
                                text = message.actionLabel,
                                style = MaterialTheme.typography.labelMedium.copy(color = PeriwinkleInk, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                Text(
                    text = if (message.isStreaming) "Streaming..." else message.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (message.isUser) ObsidianCtaContent.copy(alpha = 0.72f) else SubtleSlateInk
                    )
                )
            }
        }
    }
}

@Composable
fun FloatingAssistantFab(
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (compact) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = PeriwinkleBorder,
            contentColor = DaylightPureWhite,
            shape = CircleShape,
            modifier = modifier
                .size(54.dp)
                .testTag("floating_ai_assistant_fab")
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = "Open Agentic AI Co-Pilot",
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        ExtendedFloatingActionButton(
            onClick = onClick,
            containerColor = PeriwinkleBorder,
            contentColor = DaylightPureWhite,
            shape = CircleShape,
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Open AI Co-Pilot") },
            text = { Text("AI Co-Pilot", style = MaterialTheme.typography.labelLarge.copy(color = DaylightPureWhite, fontWeight = FontWeight.Bold)) },
            modifier = modifier.testTag("floating_ai_assistant_fab")
        )
    }
}
