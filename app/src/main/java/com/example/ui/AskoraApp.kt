package com.example.ui

import android.content.Context
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ChatMessage
import com.example.model.MessageRole
import com.example.ui.components.AskoraComposerDock
import com.example.ui.components.AskoraErrorBanner
import com.example.ui.components.AskoraTopBar
import com.example.ui.components.ChatMessageCard
import com.example.ui.components.HistorySidebarContent
import com.example.ui.components.ThinkingIndicatorCard
import com.example.ui.components.WelcomeHeroSection
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.DarkGrayBackground
import com.example.ui.theme.DarkGrayBorder
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ObsidianBlack
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AskoraApp(
    viewModel: AskoraViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val baseContext = LocalContext.current
    val localizedContext: Context = remember(baseContext, uiState.selectedLanguage) {
        val config = Configuration(baseContext.resources.configuration)
        config.setLocale(Locale.forLanguageTag(uiState.selectedLanguage.code))
        baseContext.createConfigurationContext(config)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val isWideLayout = maxWidth >= 720.dp

        if (isWideLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                HistorySidebarContent(
                    localizedContext = localizedContext,
                    conversations = uiState.conversations,
                    activeConversationId = uiState.activeConversationId,
                    onSelectConversation = { viewModel.selectConversation(it) },
                    onNewConversation = { viewModel.startNewConversation() },
                    onDeleteConversation = { viewModel.deleteConversation(it) },
                    onClearHistory = { viewModel.clearAllHistory() },
                    modifier = Modifier.width(300.dp)
                )
                VerticalDivider(color = DarkGrayBorder.copy(alpha = 0.6f), thickness = 1.dp)
                AskoraChatWorkspace(
                    localizedContext = localizedContext,
                    uiState = uiState,
                    isWideLayout = true,
                    showMenuButton = false,
                    onOpenHistory = {},
                    onViewModelAction = viewModel,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = DarkGrayBackground,
                        modifier = Modifier.width(300.dp)
                    ) {
                        HistorySidebarContent(
                            localizedContext = localizedContext,
                            conversations = uiState.conversations,
                            activeConversationId = uiState.activeConversationId,
                            onSelectConversation = { id ->
                                viewModel.selectConversation(id)
                                coroutineScope.launch { drawerState.close() }
                            },
                            onNewConversation = {
                                viewModel.startNewConversation()
                                coroutineScope.launch { drawerState.close() }
                            },
                            onDeleteConversation = { viewModel.deleteConversation(it) },
                            onClearHistory = { viewModel.clearAllHistory() },
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            ) {
                AskoraChatWorkspace(
                    localizedContext = localizedContext,
                    uiState = uiState,
                    isWideLayout = false,
                    showMenuButton = true,
                    onOpenHistory = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onViewModelAction = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun AskoraChatWorkspace(
    localizedContext: Context,
    uiState: AskoraUiState,
    isWideLayout: Boolean,
    showMenuButton: Boolean,
    onOpenHistory: () -> Unit,
    onViewModelAction: AskoraViewModel,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val generationState = uiState.generationState
    val isGenerating = generationState is GenerationUiState.Loading ||
        generationState is GenerationUiState.Streaming

    val streamingTextLength = (generationState as? GenerationUiState.Streaming)?.text?.length ?: 0

    LaunchedEffect(uiState.messages.size, streamingTextLength, generationState) {
        val totalItems = uiState.messages.size + if (isGenerating) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            AskoraTopBar(
                localizedContext = localizedContext,
                selectedLanguage = uiState.selectedLanguage,
                showMenuButton = showMenuButton,
                onOpenHistory = onOpenHistory,
                onNewConversation = { onViewModelAction.startNewConversation() },
                onSelectLanguage = { onViewModelAction.setLanguage(it) }
            )
        },
        bottomBar = {
            AskoraComposerDock(
                localizedContext = localizedContext,
                inputValue = uiState.inputDraft,
                webSearchEnabled = uiState.webSearchEnabled,
                isGenerating = isGenerating,
                onInputChange = { onViewModelAction.updateInputDraft(it) },
                onToggleWebSearch = { onViewModelAction.toggleWebSearch(it) },
                onSend = { onViewModelAction.sendMessage() },
                onStop = { onViewModelAction.stopGeneration() }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBlack,
                            DarkGrayBackground,
                            ObsidianBlack
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            // Subtle atmospheric purple/blue top ambient glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.35f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ElectricPurple.copy(alpha = 0.08f),
                                CobaltBlue.copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) {
                AnimatedVisibility(visible = generationState is GenerationUiState.Error) {
                    if (generationState is GenerationUiState.Error) {
                        AskoraErrorBanner(
                            localizedContext = localizedContext,
                            error = generationState,
                            onRetry = { prompt -> onViewModelAction.sendMessage(prompt) },
                            onDismiss = { onViewModelAction.dismissError() },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                if (uiState.messages.isEmpty() && !isGenerating) {
                    WelcomeHeroSection(
                        localizedContext = localizedContext,
                        isWideScreen = isWideLayout,
                        onSuggestionClick = { prompt -> onViewModelAction.sendMessage(prompt) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        items(uiState.messages, key = { it.id }) { msg ->
                            ChatMessageCard(
                                localizedContext = localizedContext,
                                message = msg
                            )
                        }

                        when (generationState) {
                            is GenerationUiState.Loading -> {
                                item(key = "loading_indicator") {
                                    ThinkingIndicatorCard(
                                        localizedContext = localizedContext,
                                        webSearchEnabled = generationState.webSearchEnabled
                                    )
                                }
                            }

                            is GenerationUiState.Streaming -> {
                                item(key = "streaming_message") {
                                    ChatMessageCard(
                                        localizedContext = localizedContext,
                                        message = ChatMessage(
                                            id = -1L,
                                            conversationId = generationState.conversationId,
                                            role = MessageRole.ASSISTANT,
                                            content = generationState.text,
                                            sources = generationState.sources,
                                            searchQueries = generationState.searchQueries,
                                            usedWebSearch = generationState.usedWebSearch
                                        ),
                                        isStreaming = true
                                    )
                                }
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}
