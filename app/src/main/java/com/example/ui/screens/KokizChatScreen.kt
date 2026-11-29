package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRole
import com.example.data.model.GuestTrialFeature
import com.example.ui.components.AccentTag
import com.example.ui.components.AiDisclaimerStrip
import com.example.ui.components.GuestTrialInlineBanner
import com.example.ui.components.KokizWordmarkLogo
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun KokizChatScreen(
    state: KokizUiState,
    onSelectRole: (ChatRole) -> Unit,
    onInputChanged: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryMessage: (String, String) -> Unit,
    onClearChat: () -> Unit,
    onSaveMessageToProgram: (String) -> Unit,
    onEnableKvkkConsent: () -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val listState = rememberLazyListState()

    LaunchedEffect(state.chatMessages.size, state.chatMessages.lastOrNull()?.text?.length) {
        if (state.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.chatMessages.lastIndex)
        }
    }

    val starterPrompts = listOf(
        "Kapalı aralıkta neden uç noktaları da kontrol ediyoruz?",
        "Sabit hızda neden net kuvvet sıfır olur?",
        "Etki-tepki ile denge kuvveti arasındaki fark nedir?",
        "f'(0) = 0 olduğu halde neden ekstremum olmayabilir?"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header & Role Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KokizWordmarkLogo(height = 24.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sohbet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AccentTag(
                        text = state.selectedChatRole.badge.uppercase(),
                        accentColor = colors.cyanBright,
                        containerColor = colors.cyanContainer
                    )
                }
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("chat_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Sohbeti temizle",
                        tint = colors.inkTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChatRole.entries.forEach { role ->
                    FilterChip(
                        selected = state.selectedChatRole == role,
                        onClick = { onSelectRole(role) },
                        label = {
                            Text(
                                text = role.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.violetContainer,
                            selectedLabelColor = colors.violetBright,
                            containerColor = colors.surfaceCard,
                            labelColor = colors.inkSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.selectedChatRole == role,
                            borderColor = colors.surfaceOutline,
                            selectedBorderColor = colors.violet
                        ),
                        modifier = Modifier.testTag("chat_role_${role.key}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            AiDisclaimerStrip()
            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("chat_message_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(state.chatMessages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        isBusy = state.chatIsStreaming,
                        onRetry = { failedId, prompt -> onRetryMessage(failedId, prompt) },
                        onSaveToProgram = { onSaveMessageToProgram(msg.text) }
                    )
                }

                if (state.chatMessages.size <= 1) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "HIZLI BAŞLANGIÇ SORULARI",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkTertiary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            starterPrompts.forEach { prompt ->
                                Surface(
                                    onClick = { onSendMessage(prompt) },
                                    color = colors.surfaceCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, colors.surfaceOutline)
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.hasUsedGuestTrial(GuestTrialFeature.SOHBET) && !state.chatIsStreaming) {
                GuestTrialInlineBanner(
                    featureName = "kökiz Sohbet",
                    onSignUpClick = onOpenSignUp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (!state.kvkkConsent) {
                Surface(
                    color = colors.amberContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.amberBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sohbet için KVKK anonim yapay zekâ onayını açmalısın.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onEnableKvkkConsent,
                            border = BorderStroke(1.dp, colors.amberBright),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Aç", color = colors.amberBright, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            } else {
                // Input Composer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.chatInput,
                        onValueChange = onInputChanged,
                        placeholder = {
                            Text(
                                text = "Takıldığın kavramı veya akıl yürütmeni yaz...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                        },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.violet,
                            unfocusedBorderColor = colors.surfaceOutline,
                            focusedTextColor = colors.inkPrimary,
                            unfocusedTextColor = colors.inkPrimary,
                            cursorColor = colors.cyan
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val canSend = state.chatInput.isNotBlank() && !state.chatIsStreaming
                    IconButton(
                        onClick = { onSendMessage(state.chatInput) },
                        enabled = canSend,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (canSend) colors.violet else colors.surfaceCard)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Gönder",
                            tint = if (canSend) Color.White else colors.inkTertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    isBusy: Boolean,
    onRetry: (String, String) -> Unit,
    onSaveToProgram: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = when {
                message.isError -> colors.dangerContainer
                message.isFromUser -> colors.violetContainer
                else -> colors.surfaceCard
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isFromUser) 18.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 18.dp
            ),
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    message.isError -> colors.danger.copy(alpha = 0.5f)
                    message.isFromUser -> colors.violet.copy(alpha = 0.55f)
                    else -> colors.surfaceOutline
                }
            ),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                if (!message.isFromUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (message.roleTitle.isNotBlank()) {
                            Text(
                                text = message.roleTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyanBright
                            )
                        } else {
                            KokizWordmarkLogo(height = 12.dp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Koç",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyanBright
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }
                Text(
                    text = if (message.isStreaming && message.text.isBlank()) {
                        "Yanıt hazırlanıyor..."
                    } else {
                        message.text
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary
                )
                if (message.isError && !message.retryPrompt.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onRetry(message.id, message.retryPrompt) },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, colors.inkPrimary.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("chat_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tekrar Dene",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary
                        )
                    }
                } else if (!message.isFromUser && !message.isStreaming && !message.isError && !message.id.startsWith("welcome_") && message.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSaveToProgram,
                        border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Programa Ekle",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }
        }
    }
}
