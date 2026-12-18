package com.example.data

import com.example.data.local.AskoraDao
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.data.local.encodeSources
import com.example.data.local.encodeStringArray
import com.example.data.local.toDomain
import com.example.model.ChatMessage
import com.example.model.ConversationSummary
import com.example.model.GroundingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AskoraChatRepository(private val dao: AskoraDao) {

    val conversations: Flow<List<ConversationSummary>> =
        dao.getAllConversations().map { list -> list.map { it.toDomain() } }

    fun messagesForConversation(conversationId: String): Flow<List<ChatMessage>> =
        dao.getMessagesForConversation(conversationId).map { list -> list.map { it.toDomain() } }

    suspend fun getMessagesSnapshot(conversationId: String): List<ChatMessage> =
        dao.getMessagesSnapshot(conversationId).map { it.toDomain() }

    suspend fun ensureConversation(
        conversationId: String,
        title: String,
        languageCode: String,
        timestamp: Long
    ) {
        dao.upsertConversation(
            ConversationEntity(
                id = conversationId,
                title = title,
                languageCode = languageCode,
                createdAt = timestamp,
                updatedAt = timestamp
            )
        )
    }

    suspend fun saveUserMessage(
        conversationId: String,
        content: String,
        languageCode: String
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getMessagesSnapshot(conversationId)
        val title = existing.firstOrNull()?.content?.let(::formatTitle) ?: formatTitle(content)
        val createdAt = existing.firstOrNull()?.createdAt ?: now

        dao.upsertConversation(
            ConversationEntity(
                id = conversationId,
                title = title,
                languageCode = languageCode,
                createdAt = createdAt,
                updatedAt = now
            )
        )
        dao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = "user",
                content = content,
                createdAt = now
            )
        )
    }

    suspend fun saveAssistantMessage(
        conversationId: String,
        content: String,
        sources: List<GroundingSource>,
        searchQueries: List<String>,
        usedWebSearch: Boolean,
        languageCode: String
    ) {
        val now = System.currentTimeMillis()
        val existing = dao.getMessagesSnapshot(conversationId)
        val title = existing.firstOrNull()?.content?.let(::formatTitle) ?: "ASKORA AI"
        val createdAt = existing.firstOrNull()?.createdAt ?: now

        dao.upsertConversation(
            ConversationEntity(
                id = conversationId,
                title = title,
                languageCode = languageCode,
                createdAt = createdAt,
                updatedAt = now
            )
        )
        dao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = "assistant",
                content = content,
                sourcesJson = encodeSources(sources),
                searchQueriesJson = encodeStringArray(searchQueries),
                usedWebSearch = usedWebSearch,
                createdAt = now
            )
        )
    }

    suspend fun deleteConversation(conversationId: String) {
        dao.deleteConversation(conversationId)
    }

    suspend fun clearAllConversations() {
        dao.deleteAllConversations()
    }

    private fun formatTitle(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ")
        return if (cleaned.length <= 54) cleaned else cleaned.take(51).trimEnd() + "…"
    }
}
