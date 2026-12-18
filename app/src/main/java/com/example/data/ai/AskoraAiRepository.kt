package com.example.data.ai

import android.net.Uri
import android.util.Log
import com.example.model.AiStreamEvent
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.GroundingSource
import com.example.model.MessageRole
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AskoraAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AskoraAiRepository {

    private fun buildSystemInstruction(language: AppLanguage, webSearchEnabled: Boolean): Content {
        val searchDirective = if (webSearchEnabled) {
            "You have access to Google Search grounding. Use it for current events, real-time facts, dates, prices, statistics, news, or whenever verification improves accuracy. Never fabricate URLs or sources."
        } else {
            "Web search grounding is disabled for this turn. Answer using verified reasoning without fabricating URLs."
        }
        return content {
            text(
                """
                You are ASKORA AI ("Une question, une intelligence"), an accurate, concise, modern AI assistant.
                Default interface language: ${language.instructionName} (${language.code}).
                If the user writes in another language, respond naturally in the language of their prompt; otherwise respond in ${language.instructionName}.
                $searchDirective
                Format answers clearly with well-structured paragraphs, bullet lists, or code blocks when helpful.
                """.trimIndent()
            )
        }
    }

    private fun createModel(
        modelName: String,
        thinkingLevelValue: ThinkingLevel,
        language: AppLanguage,
        webSearchEnabled: Boolean
    ): GenerativeModel {
        val toolsList = if (webSearchEnabled) listOf(Tool.googleSearch()) else emptyList()
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingLevelValue
                }
            },
            tools = toolsList.ifEmpty { null },
            systemInstruction = buildSystemInstruction(language, webSearchEnabled)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamConversationReply(
        history: List<ChatMessage>,
        userPrompt: String,
        language: AppLanguage,
        webSearchEnabled: Boolean
    ): Flow<AiStreamEvent> = flow {
        val primaryModel by lazy {
            createModel(
                modelName = PRIMARY_MODEL,
                thinkingLevelValue = ThinkingLevel.LOW,
                language = language,
                webSearchEnabled = webSearchEnabled
            )
        }
        val fallbackModel by lazy {
            createModel(
                modelName = FALLBACK_MODEL,
                thinkingLevelValue = ThinkingLevel.MINIMAL,
                language = language,
                webSearchEnabled = webSearchEnabled
            )
        }

        val chatHistory: List<Content> = history
            .filter { it.content.isNotBlank() }
            .takeLast(20)
            .map { msg ->
                content(role = if (msg.role == MessageRole.USER) "user" else "model") {
                    text(msg.content)
                }
            }

        suspend fun executeStream(model: GenerativeModel): AiStreamEvent.Completed {
            val chat = model.startChat(history = chatHistory)
            val accumulatedText = StringBuilder()
            val sourcesByUrl = linkedMapOf<String, GroundingSource>()
            val queriesSet = linkedSetOf<String>()
            var usedSearch = false

            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulatedText.append(delta)
                }

                val extracted = extractGrounding(chunk)
                if (extracted.sources.isNotEmpty() || extracted.queries.isNotEmpty()) {
                    usedSearch = true
                    extracted.sources.forEach { src ->
                        sourcesByUrl.putIfAbsent(src.url, src)
                    }
                    queriesSet.addAll(extracted.queries)
                }

                if (accumulatedText.isNotEmpty()) {
                    emit(
                        AiStreamEvent.Chunk(
                            accumulatedText = accumulatedText.toString(),
                            sources = sourcesByUrl.values.toList(),
                            searchQueries = queriesSet.toList(),
                            usedWebSearch = usedSearch
                        )
                    )
                }
            }

            return AiStreamEvent.Completed(
                fullText = accumulatedText.toString(),
                sources = sourcesByUrl.values.toList(),
                searchQueries = queriesSet.toList(),
                usedWebSearch = usedSearch
            )
        }

        val completed = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { executeStream(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { executeStream(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { executeStream(fallbackModel) }
        }

        emit(completed)
    }

    private data class ExtractedGrounding(
        val sources: List<GroundingSource>,
        val queries: List<String>
    )

    private fun extractGrounding(response: GenerateContentResponse): ExtractedGrounding {
        val metadata = response.candidates.firstOrNull()?.groundingMetadata
            ?: return ExtractedGrounding(emptyList(), emptyList())

        val queries = metadata.webSearchQueries.filter { it.isNotBlank() }
        val sources = metadata.groundingChunks.mapNotNull { chunk ->
            val web = chunk.web ?: return@mapNotNull null
            val url = web.uri?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val domain = runCatching {
                Uri.parse(url).host?.removePrefix("www.").orEmpty()
            }.getOrDefault("")
            val title = web.title?.takeIf { it.isNotBlank() }
                ?: domain.ifBlank { url }
            GroundingSource(title = title, url = url, domain = domain)
        }
        return ExtractedGrounding(sources = sources, queries = queries)
    }
}
