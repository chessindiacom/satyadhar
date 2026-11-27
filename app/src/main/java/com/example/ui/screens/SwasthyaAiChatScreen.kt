package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.FlowingTirangaRibbon
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavyMid
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictRedSoft
import com.example.viewmodel.AiChatUiState
import com.example.viewmodel.AiChatViewModel
import com.example.viewmodel.ChatMessageItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwasthyaAiChatScreen(
    chatState: AiChatUiState,
    profile: UserProfile,
    todaySteps: Int,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onToggleSearchGrounding: () -> Unit,
    onResetChat: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    BackHandler(onBack = onClose)

    LaunchedEffect(chatState.messages.size, chatState.messages.lastOrNull()?.text?.length) {
        if (chatState.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatState.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AshokaNavyDeep)
            .imePadding()
    ) {
        // Header with Flowing Tiranga Ribbon & Google Search Grounding Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AshokaNavyMid)
                .statusBarsPadding()
        ) {
            FlowingTirangaRibbon()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("ai_chat_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = TirangaSaffron,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Swasthya Mitra AI",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "Multi-turn Guide • Live Google Search Grounding",
                        style = MaterialTheme.typography.labelSmall,
                        color = AshokaChakraBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onResetChat,
                    enabled = !chatState.isGenerating,
                    modifier = Modifier.testTag("ai_chat_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New conversation",
                        tint = TextSecondary
                    )
                }
            }

            // Google Search Grounding Status & Toggle Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onToggleSearchGrounding,
                    shape = RoundedCornerShape(50),
                    color = if (chatState.searchGroundingEnabled) TirangaGreenSoft else GlassCardBg,
                    border = BorderStroke(
                        1.dp,
                        if (chatState.searchGroundingEnabled) TirangaGreenBright else GlassBorder
                    ),
                    modifier = Modifier.testTag("ai_chat_search_grounding_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = if (chatState.searchGroundingEnabled) TirangaGreenBright else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (chatState.searchGroundingEnabled) "Google Search Grounding: ON" else "Google Search Grounding: OFF",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (chatState.searchGroundingEnabled) TirangaGreenBright else TextSecondary
                        )
                    }
                }
                Text(
                    text = "${profile.language.nativeName} • $todaySteps steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GlassBorder)
            )
        }

        // Scrollable Multi-Turn Conversation Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chatState.messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    onOpenUrl = { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                )
            }

            if (chatState.errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VerdictRedSoft,
                        border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = VerdictRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = chatState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Quick-Ask Indian Health Starter Prompts
        if (chatState.messages.size <= 2 && !chatState.isGenerating) {
            val prompts = AiChatViewModel.starterPrompts(profile.language)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(prompts) { prompt ->
                    Surface(
                        onClick = { onSend(prompt) },
                        shape = RoundedCornerShape(50),
                        color = GlassCardElevated,
                        border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("ai_starter_prompt_chip")
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Bottom Message Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AshokaNavyMid)
                .border(1.dp, GlassBorder)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = chatState.inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "Ask about FSSAI alerts, ingredients, thali, or yoga...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TirangaSaffron,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = AshokaNavyDeep,
                    unfocusedContainerColor = AshokaNavyDeep
                )
            )

            Surface(
                onClick = { onSend(null) },
                enabled = !chatState.isGenerating && chatState.inputText.isNotBlank(),
                shape = CircleShape,
                color = if (!chatState.isGenerating && chatState.inputText.isNotBlank()) TirangaSaffron else GlassCardBg,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_chat_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (chatState.isGenerating) {
                        CircularProgressIndicator(
                            color = TirangaSaffron,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (chatState.inputText.isNotBlank()) AshokaNavyDeep else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessageItem,
    onOpenUrl: (String) -> Unit
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bgColor = if (message.isUser) TirangaSaffronSoft else GlassCardBg
    val borderColor = if (message.isUser) TirangaSaffron.copy(alpha = 0.65f) else AshokaChakraBlue.copy(alpha = 0.4f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth(if (message.isUser) 0.86f else 0.94f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = TirangaSaffron,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (message.usedGoogleSearch) "Swasthya Mitra • Google Search Grounded" else "Swasthya Mitra AI",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AshokaChakraBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (message.text.isBlank() && message.isStreaming) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = AshokaChakraBlue,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (message.usedGoogleSearch) "Searching live web & composing guidance..." else "Thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }

                // Live Google Search Grounding Source Citations
                if (message.citations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Verified Web Sources (Google Search):",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TirangaGreenBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.citations.take(5).forEach { citation ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AshokaNavyDeep,
                                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenUrl(citation.url) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = AshokaChakraBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = citation.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AshokaChakraBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
