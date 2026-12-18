package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.ChatMessage
import com.example.model.ConversationSummary
import com.example.model.GroundingSource
import com.example.model.MessageRole
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val languageCode: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conversationId")]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val conversationId: String,
    val role: String,
    val content: String,
    val sourcesJson: String = "[]",
    val searchQueriesJson: String = "[]",
    val usedWebSearch: Boolean = false,
    val createdAt: Long
)

fun ConversationEntity.toDomain(): ConversationSummary = ConversationSummary(
    id = id,
    title = title,
    languageCode = languageCode,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun MessageEntity.toDomain(): ChatMessage = ChatMessage(
    id = id,
    conversationId = conversationId,
    role = if (role == "user") MessageRole.USER else MessageRole.ASSISTANT,
    content = content,
    sources = decodeSources(sourcesJson),
    searchQueries = decodeStringArray(searchQueriesJson),
    usedWebSearch = usedWebSearch,
    createdAt = createdAt
)

fun encodeSources(sources: List<GroundingSource>): String {
    val array = JSONArray()
    sources.forEach { source ->
        val obj = JSONObject()
        obj.put("title", source.title)
        obj.put("url", source.url)
        obj.put("domain", source.domain)
        array.put(obj)
    }
    return array.toString()
}

fun decodeSources(json: String): List<GroundingSource> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val url = obj.optString("url")
                if (url.isNotBlank()) {
                    add(
                        GroundingSource(
                            title = obj.optString("title").ifBlank { url },
                            url = url,
                            domain = obj.optString("domain")
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

fun encodeStringArray(items: List<String>): String {
    val array = JSONArray()
    items.forEach { array.put(it) }
    return array.toString()
}

fun decodeStringArray(json: String): List<String> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    }.getOrDefault(emptyList())
}
