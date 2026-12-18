package com.example.ui

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AskoraChatRepository
import com.example.data.ai.AskoraAiRepository
import com.example.data.local.AskoraDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.AiStreamEvent
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.ConversationSummary
import com.example.model.GroundingSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private const val TAG = "AskoraViewModel"

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Loading(val webSearchEnabled: Boolean) : GenerationUiState
    data class Streaming(
        val conversationId: String,
        val text: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String>,
        val usedWebSearch: Boolean
    ) : GenerationUiState

    data class Error(
        val message: String,
        val retryPrompt: String? = null
    ) : GenerationUiState
}

data class AskoraUiState(
    val activeConversationId: String? = null,
    val conversations: List<ConversationSummary> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val generationState: GenerationUiState = GenerationUiState.Idle,
    val selectedLanguage: AppLanguage = AppLanguage.FRENCH,
    val webSearchEnabled: Boolean = true,
    val inputDraft: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class AskoraViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AskoraDatabase.getInstance(application)
    private val chatRepository = AskoraChatRepository(database.askoraDao())
    private val aiRepository = AskoraAiRepository()
    private val preferencesRepository = UserPreferencesRepository(application)

    private val activeConversationIdFlow = MutableStateFlow<String?>(null)
    private val generationStateFlow = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    private val inputDraftFlow = MutableStateFlow("")

    private var activeGenerationJob: Job? = null

    private val activeMessagesFlow = activeConversationIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else chatRepository.messagesForConversation(id)
    }

    val uiState: StateFlow<AskoraUiState> = combine(
        activeConversationIdFlow,
        chatRepository.conversations,
        activeMessagesFlow,
        generationStateFlow,
        preferencesRepository.languageFlow,
        preferencesRepository.webSearchEnabledFlow,
        inputDraftFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        AskoraUiState(
            activeConversationId = values[0] as String?,
            conversations = values[1] as List<ConversationSummary>,
            messages = values[2] as List<ChatMessage>,
            generationState = values[3] as GenerationUiState,
            selectedLanguage = values[4] as AppLanguage,
            webSearchEnabled = values[5] as Boolean,
            inputDraft = values[6] as String
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AskoraUiState()
    )

    fun updateInputDraft(value: String) {
        inputDraftFlow.value = value
    }

    fun startNewConversation() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        generationStateFlow.value = GenerationUiState.Idle
        activeConversationIdFlow.value = null
        inputDraftFlow.value = ""
    }

    fun selectConversation(conversationId: String) {
        if (activeConversationIdFlow.value == conversationId) return
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        generationStateFlow.value = GenerationUiState.Idle
        activeConversationIdFlow.value = conversationId
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            if (activeConversationIdFlow.value == conversationId) {
                activeGenerationJob?.cancel()
                activeGenerationJob = null
                generationStateFlow.value = GenerationUiState.Idle
                activeConversationIdFlow.value = null
            }
            chatRepository.deleteConversation(conversationId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            activeGenerationJob?.cancel()
            activeGenerationJob = null
            generationStateFlow.value = GenerationUiState.Idle
            activeConversationIdFlow.value = null
            chatRepository.clearAllConversations()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun toggleWebSearch(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setWebSearchEnabled(enabled)
        }
    }

    fun dismissError() {
        if (generationStateFlow.value is GenerationUiState.Error) {
            generationStateFlow.value = GenerationUiState.Idle
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        generationStateFlow.value = GenerationUiState.Idle
    }

    fun sendMessage(rawPrompt: String = uiState.value.inputDraft) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank()) return
        if (generationStateFlow.value is GenerationUiState.Loading ||
            generationStateFlow.value is GenerationUiState.Streaming
        ) {
            return
        }

        val currentState = uiState.value
        val language = currentState.selectedLanguage
        val webSearchEnabled = currentState.webSearchEnabled
        val localizedCtx = localizedContext(language)

        if (!hasNetworkConnection()) {
            generationStateFlow.value = GenerationUiState.Error(
                message = localizedCtx.getString(R.string.error_no_internet),
                retryPrompt = prompt
            )
            return
        }

        inputDraftFlow.value = ""
        val conversationId = currentState.activeConversationId ?: UUID.randomUUID().toString().also {
            activeConversationIdFlow.value = it
        }

        activeGenerationJob = viewModelScope.launch {
            generationStateFlow.value = GenerationUiState.Loading(webSearchEnabled)
            try {
                val priorHistory = chatRepository.getMessagesSnapshot(conversationId)
                chatRepository.saveUserMessage(
                    conversationId = conversationId,
                    content = prompt,
                    languageCode = language.code
                )

                var completedEvent: AiStreamEvent.Completed? = null

                aiRepository.streamConversationReply(
                    history = priorHistory,
                    userPrompt = prompt,
                    language = language,
                    webSearchEnabled = webSearchEnabled
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Chunk -> {
                            generationStateFlow.value = GenerationUiState.Streaming(
                                conversationId = conversationId,
                                text = event.accumulatedText,
                                sources = event.sources,
                                searchQueries = event.searchQueries,
                                usedWebSearch = event.usedWebSearch
                            )
                        }

                        is AiStreamEvent.Completed -> {
                            completedEvent = event
                        }
                    }
                }

                val finalReply = completedEvent
                if (finalReply == null || finalReply.fullText.isBlank()) {
                    generationStateFlow.value = GenerationUiState.Error(
                        message = localizedCtx.getString(R.string.error_empty_response),
                        retryPrompt = prompt
                    )
                    return@launch
                }

                chatRepository.saveAssistantMessage(
                    conversationId = conversationId,
                    content = finalReply.fullText,
                    sources = finalReply.sources,
                    searchQueries = finalReply.searchQueries,
                    usedWebSearch = finalReply.usedWebSearch,
                    languageCode = language.code
                )
                generationStateFlow.value = GenerationUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out", e)
                generationStateFlow.value = GenerationUiState.Error(
                    message = localizedCtx.getString(R.string.error_timeout),
                    retryPrompt = prompt
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini generation failed", e)
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: e.javaClass.simpleName
                generationStateFlow.value = GenerationUiState.Error(
                    message = localizedCtx.getString(R.string.error_generic, detail),
                    retryPrompt = prompt
                )
            }
        }
    }

    private fun localizedContext(language: AppLanguage): Context {
        val app = getApplication<Application>()
        val config = Configuration(app.resources.configuration)
        config.setLocale(Locale.forLanguageTag(language.code))
        return app.createConfigurationContext(config)
    }

    private fun hasNetworkConnection(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return true
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
