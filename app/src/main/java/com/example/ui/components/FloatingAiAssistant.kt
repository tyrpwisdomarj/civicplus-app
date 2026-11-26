package com.example.ui.components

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.ui.theme.*
import com.example.viewmodel.CivicUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingAiAssistantSheet(
    state: CivicUiState,
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    if (!state.isAssistantOpen) return

    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.assistantMessages.size, state.assistantMessages.lastOrNull()?.text?.length) {
        if (state.assistantMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.assistantMessages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "Summarize critical Kerala hazards right now",
        "Is Pathanamthitta to Wayanad corridor safe?",
        "How do I file a 1930 cyber scam petition?",
        "Check my active PNR & police cases"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DaylightPureWhite,
        dragHandle = { BottomSheetDefaults.DragHandle(color = DividerSlate) },
        modifier = Modifier.testTag("ai_assistant_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Gradient Header + Compact Helpline Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(CivicTeal, SkyBluePrimary, PoliceIndigo))
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DaylightPureWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = DaylightPureWhite)
                        }
                        Column {
                            Text(
                                "CivicTriage Live AI Assistant",
                                style = MaterialTheme.typography.titleMedium.copy(color = DaylightPureWhite)
                            )
                            Text(
                                "Context-aware · ${state.tickets.size} tickets · ${state.openPoliceCaseCount} police · ${state.corridorHazards.size} corridor alerts",
                                style = MaterialTheme.typography.bodySmall.copy(color = DaylightPureWhite.copy(alpha = 0.9f))
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("assistant_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close AI Assistant", tint = DaylightPureWhite)
                    }
                }
                EmergencyHelplineStrip(compact = true)
            }

            // Quick context prompts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEachIndexed { idx, prompt ->
                    AssistChip(
                        onClick = { onSendMessage(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = {
                            Icon(Icons.Outlined.TipsAndUpdates, contentDescription = null, modifier = Modifier.size(15.dp), tint = SkyBluePrimary)
                        },
                        modifier = Modifier.testTag("assistant_quick_prompt_$idx")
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
                items(state.assistantMessages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }
            }

            if (state.assistantError != null) {
                Surface(
                    color = CriticalSoftBg,
                    border = BorderStroke(1.dp, CriticalBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = state.assistantError,
                        style = MaterialTheme.typography.bodySmall.copy(color = CriticalRose),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            HorizontalDivider(color = DividerSlate)

            // Input Row with Compact Multilingual Voice Control
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Ask in English, Malayalam, or Manglish...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assistant_input_field"),
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 3
                    )
                    FilledIconButton(
                        onClick = {
                            val toSend = input.trim()
                            if (toSend.isNotBlank()) {
                                onSendMessage(toSend)
                                input = ""
                            }
                        },
                        enabled = input.isNotBlank() && !state.isAssistantStreaming,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = CivicTeal),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("assistant_send_button")
                    ) {
                        if (state.isAssistantStreaming) {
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
private fun ChatBubble(message: ChatMessage) {
    val align = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleBg = if (message.isUser) SkyBluePrimary else SoftSlateSurface
    val textColor = if (message.isUser) DaylightPureWhite else DeepSlateInk

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isUser) 16.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 16.dp
            ),
            color = bubbleBg,
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = message.text.ifBlank { if (message.isStreaming) "Analyzing live Kerala session data..." else "" },
                    style = MaterialTheme.typography.bodyMedium.copy(color = textColor, lineHeight = 20.sp)
                )
                Text(
                    text = if (message.isStreaming) "Streaming..." else message.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (message.isUser) DaylightPureWhite.copy(alpha = 0.75f) else SubtleSlateInk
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
            containerColor = PoliceRoyalNavy,
            contentColor = DaylightPureWhite,
            shape = CircleShape,
            modifier = modifier
                .size(50.dp)
                .testTag("floating_ai_assistant_fab")
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = "Open Civic AI Assistant",
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        ExtendedFloatingActionButton(
            onClick = onClick,
            containerColor = PoliceRoyalNavy,
            contentColor = DaylightPureWhite,
            shape = CircleShape,
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Open AI Assistant") },
            text = { Text("Civic AI", style = MaterialTheme.typography.labelLarge.copy(color = DaylightPureWhite, fontWeight = FontWeight.Bold)) },
            modifier = modifier.testTag("floating_ai_assistant_fab")
        )
    }
}
