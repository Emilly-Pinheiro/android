/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2025 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

@file:Suppress("MagicNumber")

package com.nextcloud.client.assistant.chat

import android.content.ClipData
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextcloud.ui.composeComponents.state.CenteredLoadingIndicator
import com.nextcloud.ui.composeComponents.state.EmptyStateContent
import com.nextcloud.ui.composeComponents.text.PulsingText
import com.nextcloud.utils.AppConstants
import com.nextcloud.utils.extensions.isHuman
import com.nextcloud.utils.extensions.time
import com.owncloud.android.R
import com.owncloud.android.lib.resources.assistant.chat.model.ChatMessage
import kotlinx.coroutines.launch
import java.time.Instant

private val MIN_CHAT_HEIGHT = 60.dp
private val CHAT_BUBBLE_CORNER_RADIUS = 8.dp
private val ASSISTANT_ICON_SIZE = 40.dp

@Composable
fun ChatContent(chatViewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val uiState by chatViewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    val messages = uiState.messages()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    when (uiState) {
        is ChatUIState.Loading -> {
            CenteredLoadingIndicator(modifier)
        }

        is ChatUIState.Empty -> {
            EmptyStateContent(
                modifier = modifier,
                iconRes = R.drawable.ic_assistant,
                titleRes = R.string.assistant_screen_empty_content_title,
                descriptionRes = R.string.assistant_screen_empty_content_description,
                iconSize = 48.dp,
                iconTint = colorResource(R.color.secondary_text_color),
                descriptionColor = colorResource(R.color.secondary_text_color)
            )
        }

        is ChatUIState.Error -> {
            val errorState = uiState as ChatUIState.Error
            ChatMessageList(
                messages = messages,
                showTypingIndicator = false,
                modifier = modifier,
                listState = listState,
                bottomSlot = {
                    Column {
                        ChatErrorBanner(errorState.errorType)
                        if (errorState.errorType == ChatErrorType.GenerateResponse) {
                            RetryButton(onClick = { chatViewModel.retryResponseGeneration() })
                        }
                    }
                }
            )
        }

        is ChatUIState.RetryAvailable -> {
            ChatMessageList(
                messages = messages,
                showTypingIndicator = false,
                modifier = modifier,
                listState = listState,
                bottomSlot = {
                    RetryButton(onClick = { chatViewModel.retryResponseGeneration() })
                }
            )
        }

        is ChatUIState.Thinking -> {
            ChatMessageList(
                messages = messages,
                showTypingIndicator = true,
                modifier = modifier,
                listState = listState
            )
        }

        is ChatUIState.Content,
        is ChatUIState.Sending -> {
            ChatMessageList(
                messages = messages,
                showTypingIndicator = false,
                modifier = modifier,
                listState = listState
            )
        }
    }
}

@Composable
private fun ChatMessageList(
    messages: List<ChatMessage>,
    showTypingIndicator: Boolean,
    modifier: Modifier = Modifier,
    listState: LazyListState,
    bottomSlot: (@Composable () -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Bottom,
        state = listState
    ) {
        items(messages, key = { it.id }) { message ->
            if (message.isHuman()) {
                UserMessageItem(message)
            } else {
                AssistantMessageItem(message)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (showTypingIndicator) {
            item {
                AssistantTypingIndicator()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        bottomSlot?.let {
            item { it() }
        }
    }
}

@Composable
private fun ChatErrorBanner(errorType: ChatErrorType) {
    val messageRes = when (errorType) {
        ChatErrorType.LoadMessages -> R.string.assistant_screen_chat_fetch_error
        ChatErrorType.SendMessage -> R.string.assistant_screen_chat_create_error
        ChatErrorType.GenerateResponse -> R.string.assistant_screen_chat_generate_error
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(12.dp)
    ) {
        Text(
            text = stringResource(messageRes),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun RetryButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onClick) {
            Text(text = stringResource(R.string.assistant_screen_retry_response_generation))
        }
    }
}

@Composable
private fun AssistantTypingIndicator() {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            AssistantAvatar(animated = true)
            ChatMessageBubble(alignEnd = false) {
                TypingAnimation()
            }
        }
    }
}

@Composable
private fun AssistantAvatar(animated: Boolean) {
    val scale = if (animated) {
        val infiniteTransition = rememberInfiniteTransition(label = "assistant_icon_animation")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(AppConstants.MILLIS_PER_SECOND, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale_animation"
        ).value
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .size(ASSISTANT_ICON_SIZE)
            .clip(CircleShape)
            .background(color = colorResource(R.color.bg_message_bubble)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_assistant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = if (animated) Modifier.scale(scale) else Modifier
        )
    }
}

@Composable
private fun ChatMessageBubble(
    alignEnd: Boolean,
    copyText: String? = null,
    content: @Composable () -> Unit
) {
    val bubbleModifier = Modifier
        .padding(
            start = if (alignEnd) 16.dp else 8.dp,
            end = if (alignEnd) 8.dp else 16.dp
        )
        .defaultMinSize(minHeight = MIN_CHAT_HEIGHT)
        .clip(
            RoundedCornerShape(
                topEnd = CHAT_BUBBLE_CORNER_RADIUS,
                topStart = CHAT_BUBBLE_CORNER_RADIUS,
                bottomStart = if (alignEnd) CHAT_BUBBLE_CORNER_RADIUS else 0.dp,
                bottomEnd = if (alignEnd) 0.dp else CHAT_BUBBLE_CORNER_RADIUS
            )
        )
        .background(color = colorResource(R.color.bg_message_bubble))

    if (copyText != null) {
        CopyableMessageBubble(text = copyText, modifier = bubbleModifier, content = content)
    } else {
        Box(modifier = bubbleModifier) {
            content()
        }
    }
}

@Composable
private fun TypingAnimation() {
    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.Start) {
        PulsingText(
            text = stringResource(R.string.assistant_thinking),
            color = colorResource(R.color.text_color),
            style = TextStyle(fontSize = 16.sp),
            durationMillis = 600,
            easing = LinearEasing,
            label = "typing_animation"
        )
    }
}

@Composable
private fun CopyableMessageBubble(text: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .combinedClickable(onClick = {}, onLongClick = { showMenu = true })
    ) {
        content()
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.common_copy)) },
                onClick = {
                    scope.launch {
                        val plainText = ClipData.newPlainText(null, text).toClipEntry()
                        clipboard.setClipEntry(plainText)
                    }
                    showMenu = false
                }
            )
        }
    }
}

@Composable
private fun AssistantMessageItem(message: ChatMessage) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            AssistantAvatar(animated = false)
            ChatMessageBubble(alignEnd = false, copyText = message.content) {
                MessageTextItem(message)
            }
        }
    }
}

@Composable
private fun UserMessageItem(message: ChatMessage) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        ChatMessageBubble(alignEnd = true, copyText = message.content) {
            MessageTextItem(message)
        }
    }
}

@Composable
private fun MessageTextItem(message: ChatMessage) {
    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.Start) {
        Text(
            text = message.content,
            style = TextStyle(color = colorResource(R.color.text_color), fontSize = 16.sp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message.time(),
            style = TextStyle(color = colorResource(R.color.secondary_text_color), fontSize = 12.sp),
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageTextItemPreview() {
    val mockMessages = listOf(
        ChatMessage(
            id = 1,
            sessionId = 101,
            role = "human",
            content = "Hey, how are you?",
            timestamp = Instant.now().epochSecond,
            ocpTaskId = null,
            sources = "",
            attachments = emptyList()
        ),
        ChatMessage(
            id = 2,
            sessionId = 101,
            role = "assistant",
            content = "I'm good! Here's a message from yesterday.",
            timestamp = Instant.now().minusSeconds(86_400).epochSecond,
            ocpTaskId = null,
            sources = "",
            attachments = emptyList()
        )
    )

    Column(modifier = Modifier.padding(16.dp)) {
        mockMessages.forEach { message ->
            MessageTextItem(message = message)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
