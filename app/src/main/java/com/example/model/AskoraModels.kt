package com.example.model

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val shortBadge: String,
    val instructionName: String
) {
    FRENCH("fr", "Français", "FR", "French"),
    ENGLISH("en", "English", "EN", "English"),
    SPANISH("es", "Español", "ES", "Spanish"),
    GERMAN("de", "Deutsch", "DE", "German"),
    ARABIC("ar", "العربية", "AR", "Arabic");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FRENCH
    }
}

data class GroundingSource(
    val title: String,
    val url: String,
    val domain: String
)

enum class MessageRole {
    USER,
    ASSISTANT
}

data class ChatMessage(
    val id: Long = 0L,
    val conversationId: String,
    val role: MessageRole,
    val content: String,
    val sources: List<GroundingSource> = emptyList(),
    val searchQueries: List<String> = emptyList(),
    val usedWebSearch: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ConversationSummary(
    val id: String,
    val title: String,
    val languageCode: String,
    val createdAt: Long,
    val updatedAt: Long
)

sealed interface AiStreamEvent {
    data class Chunk(
        val accumulatedText: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String>,
        val usedWebSearch: Boolean
    ) : AiStreamEvent

    data class Completed(
        val fullText: String,
        val sources: List<GroundingSource>,
        val searchQueries: List<String>,
        val usedWebSearch: Boolean
    ) : AiStreamEvent
}
