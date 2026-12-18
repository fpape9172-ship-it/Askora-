package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PublicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.ConversationSummary
import com.example.model.GroundingSource
import com.example.model.MessageRole
import com.example.ui.GenerationUiState
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.DarkGrayBackground
import com.example.ui.theme.DarkGrayBorder
import com.example.ui.theme.DarkGrayElevated
import com.example.ui.theme.DarkGrayHighest
import com.example.ui.theme.DarkGraySurface
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LuminousBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnBlueContainer
import com.example.ui.theme.OnErrorContainerDark
import com.example.ui.theme.OnPurpleContainer
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.util.Date

@Composable
fun AskoraTopBar(
    localizedContext: Context,
    selectedLanguage: AppLanguage,
    showMenuButton: Boolean,
    onOpenHistory: () -> Unit,
    onNewConversation: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    var languageMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = DarkGrayBackground.copy(alpha = 0.94f),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("history_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = localizedContext.getString(R.string.open_history_cd),
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(ElectricPurple, CobaltBlue))
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localizedContext.getString(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = localizedContext.getString(R.string.app_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftViolet,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    Surface(
                        color = DarkGrayElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkGrayBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { languageMenuExpanded = true }
                            .testTag("language_selector_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = localizedContext.getString(R.string.language_label),
                                tint = LuminousBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedLanguage.shortBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = languageMenuExpanded,
                        onDismissRequest = { languageMenuExpanded = false },
                        modifier = Modifier
                            .background(DarkGrayElevated)
                            .border(1.dp, DarkGrayBorder, RoundedCornerShape(12.dp))
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val isSelected = lang == selectedLanguage
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = lang.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isSelected) SoftViolet else TextPrimary
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = SoftViolet,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    languageMenuExpanded = false
                                    onSelectLanguage(lang)
                                },
                                modifier = Modifier.testTag("language_option_${lang.code}")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    color = DeepPurpleContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onNewConversation)
                        .testTag("new_conversation_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = localizedContext.getString(R.string.new_conversation),
                            tint = OnPurpleContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = DarkGrayBorder.copy(alpha = 0.6f), thickness = 1.dp)
        }
    }
}

@Composable
fun HistorySidebarContent(
    localizedContext: Context,
    conversations: List<ConversationSummary>,
    activeConversationId: String?,
    onSelectConversation: (String) -> Unit,
    onNewConversation: () -> Unit,
    onDeleteConversation: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(DarkGrayBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp)
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(ElectricPurple, CobaltBlue)))
                .clickable(onClick = onNewConversation)
                .testTag("sidebar_new_conversation_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedContext.getString(R.string.new_conversation),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = LuminousBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = localizedContext.getString(R.string.history_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            if (conversations.isNotEmpty()) {
                IconButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = localizedContext.getString(R.string.clear_history),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (conversations.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = localizedContext.getString(R.string.history_empty),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = localizedContext.getString(R.string.history_empty_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(conversations, key = { it.id }) { conversation ->
                    val isSelected = conversation.id == activeConversationId
                    Surface(
                        color = if (isSelected) DeepPurpleContainer else DarkGraySurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) ElectricPurple.copy(alpha = 0.7f) else DarkGrayBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectConversation(conversation.id) }
                            .testTag("history_item_${conversation.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conversation.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = DateFormat.getDateTimeInstance(
                                        DateFormat.SHORT,
                                        DateFormat.SHORT
                                    ).format(Date(conversation.updatedAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            IconButton(
                                onClick = { onDeleteConversation(conversation.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_conversation_${conversation.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = localizedContext.getString(R.string.delete_conversation),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = DarkGrayBorder.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = localizedContext.getString(R.string.free_badge),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WelcomeHeroSection(
    localizedContext: Context,
    isWideScreen: Boolean,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = remember(localizedContext) {
        listOf(
            localizedContext.getString(R.string.suggestion_1),
            localizedContext.getString(R.string.suggestion_2),
            localizedContext.getString(R.string.suggestion_3),
            localizedContext.getString(R.string.suggestion_4)
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(124.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ElectricPurple.copy(alpha = 0.35f),
                                CobaltBlue.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Image(
                painter = painterResource(id = R.drawable.img_askora_orb_1797345307840),
                contentDescription = localizedContext.getString(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(102.dp)
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(ElectricPurple, CobaltBlue)),
                        CircleShape
                    )
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            color = DeepBlueContainer,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, CobaltBlue.copy(alpha = 0.45f))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = LuminousBlue,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = localizedContext.getString(R.string.welcome_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnBlueContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = localizedContext.getString(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedContext.getString(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 520.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isWideScreen) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 720.dp)
            ) {
                suggestions.chunked(2).forEachIndexed { rowIndex, rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEachIndexed { colIndex, prompt ->
                            val idx = rowIndex * 2 + colIndex
                            SuggestionCard(
                                text = prompt,
                                onClick = { onSuggestionClick(prompt) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("suggestion_chip_$idx")
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                suggestions.forEachIndexed { idx, prompt ->
                    SuggestionCard(
                        text = prompt,
                        onClick = { onSuggestionClick(prompt) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("suggestion_chip_$idx")
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkGrayElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkGrayBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepPurpleContainer)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = SoftViolet,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageCard(
    localizedContext: Context,
    message: ChatMessage,
    isStreaming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    if (isUser) {
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = modifier.fillMaxWidth()
        ) {
            Surface(
                color = DarkGrayHighest,
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 6.dp
                ),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            ElectricPurple.copy(alpha = 0.55f),
                            CobaltBlue.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier.widthIn(max = 580.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = localizedContext.getString(R.string.user_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftViolet
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }
        }
    } else {
        Surface(
            color = DarkGrayElevated,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, DarkGrayBorder),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(listOf(ElectricPurple, CobaltBlue))
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = localizedContext.getString(R.string.assistant_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        if (message.usedWebSearch) {
                            Surface(
                                color = DeepBlueContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CobaltBlue.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = LuminousBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Google Search",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnBlueContainer
                                    )
                                }
                            }
                        }
                    }

                    if (!isStreaming && message.content.isNotBlank()) {
                        Surface(
                            color = if (copied) DeepBlueContainer else DarkGrayHighest,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (copied) EmeraldLive.copy(alpha = 0.6f) else DarkGrayBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(message.content))
                                    copied = true
                                }
                                .testTag("copy_answer_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = localizedContext.getString(R.string.copy_answer),
                                    tint = if (copied) EmeraldLive else TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (copied) {
                                        localizedContext.getString(R.string.copied_feedback)
                                    } else {
                                        localizedContext.getString(R.string.copy_answer)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (copied) EmeraldLive else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AskoraFormattedText(
                    markdown = message.content,
                    textColor = TextPrimary
                )

                if (message.searchQueries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = localizedContext.getString(R.string.search_queries_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.searchQueries.distinct().forEach { query ->
                            Surface(
                                color = DarkGraySurface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, DarkGrayBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = SoftViolet,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = query,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (message.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = DarkGrayBorder.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = localizedContext.getString(R.string.sources_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminousBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        message.sources.forEachIndexed { index, source ->
                            ClickableSourceChip(
                                index = index,
                                source = source,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri(source.url)
                                    }.onFailure {
                                        Toast.makeText(
                                            localizedContext,
                                            localizedContext.getString(R.string.error_open_link),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClickableSourceChip(
    index: Int,
    source: GroundingSource,
    onClick: () -> Unit
) {
    Surface(
        color = DeepBlueContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CobaltBlue.copy(alpha = 0.5f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("source_chip_$index")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .widthIn(max = 260.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(CobaltBlue.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LuminousBlue
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = source.title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = OnBlueContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (source.domain.isNotBlank()) {
                    Text(
                        text = source.domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousBlue.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = source.url,
                tint = LuminousBlue,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun ThinkingIndicatorCard(
    localizedContext: Context,
    webSearchEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "askora_pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = DarkGrayElevated,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(ElectricPurple.copy(alpha = 0.6f), CobaltBlue.copy(alpha = 0.6f)))
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricPurple, CobaltBlue)))
            ) {
                Icon(
                    imageVector = if (webSearchEnabled) Icons.Rounded.Public else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (webSearchEnabled) {
                    localizedContext.getString(R.string.searching_web)
                } else {
                    localizedContext.getString(R.string.thinking_status)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun AskoraErrorBanner(
    localizedContext: Context,
    error: GenerationUiState.Error,
    onRetry: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ErrorContainerDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ErrorCoral,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnErrorContainerDark
                )
                if (!error.retryPrompt.isNullOrBlank()) {
                    TextButton(
                        onClick = { onRetry(error.retryPrompt) },
                        colors = ButtonDefaults.textButtonColors(contentColor = ErrorCoral),
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = localizedContext.getString(R.string.retry_action),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = localizedContext.getString(R.string.dismiss_error_cd),
                    tint = OnErrorContainerDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AskoraComposerDock(
    localizedContext: Context,
    inputValue: String,
    webSearchEnabled: Boolean,
    isGenerating: Boolean,
    onInputChange: (String) -> Unit,
    onToggleWebSearch: (Boolean) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkGrayBackground.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 840.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Surface(
                        color = if (webSearchEnabled) DeepBlueContainer else DarkGraySurface,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(
                            1.dp,
                            if (webSearchEnabled) CobaltBlue.copy(alpha = 0.65f) else DarkGrayBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onToggleWebSearch(!webSearchEnabled) }
                            .testTag("web_search_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (webSearchEnabled) Icons.Rounded.Public else Icons.Rounded.PublicOff,
                                contentDescription = localizedContext.getString(R.string.web_search_label),
                                tint = if (webSearchEnabled) LuminousBlue else TextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (webSearchEnabled) {
                                    localizedContext.getString(R.string.web_search_on)
                                } else {
                                    localizedContext.getString(R.string.web_search_off)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (webSearchEnabled) OnBlueContainer else TextSecondary
                            )
                        }
                    }

                    Text(
                        text = localizedContext.getString(R.string.free_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = inputValue,
                        onValueChange = onInputChange,
                        placeholder = {
                            Text(
                                text = localizedContext.getString(R.string.input_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                        maxLines = 5,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (!isGenerating && inputValue.isNotBlank()) {
                                    onSend()
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkGrayElevated,
                            unfocusedContainerColor = DarkGraySurface,
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = DarkGrayBorder,
                            cursorColor = SoftViolet,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_input")
                    )

                    if (isGenerating) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(ErrorContainerDark)
                                .border(1.dp, ErrorCoral.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .clickable(onClick = onStop)
                                .testTag("stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = localizedContext.getString(R.string.stop_generation),
                                tint = ErrorCoral,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        val canSend = inputValue.isNotBlank()
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (canSend) {
                                        Brush.linearGradient(listOf(ElectricPurple, CobaltBlue))
                                    } else {
                                        Brush.linearGradient(listOf(DarkGrayHighest, DarkGrayElevated))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (canSend) Color.Transparent else DarkGrayBorder,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable(enabled = canSend, onClick = onSend)
                                .testTag("send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = localizedContext.getString(R.string.send_message),
                                tint = if (canSend) TextPrimary else TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
