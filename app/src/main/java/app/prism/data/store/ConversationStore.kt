package app.prism.data.store

import android.content.Context
import app.prism.core.model.LaneStatus
import app.prism.core.model.LaneUi
import app.prism.core.model.ProviderId
import com.google.gson.Gson
import java.io.File

data class PersistedLane(
    val provider: ProviderId,
    val text: String,
    val modelId: String,
    val status: LaneStatus,
    val elapsedMs: Long,
    val tokensOut: Int,
    val authLabel: String = "",
    val errorMessage: String? = null,
    val vote: Int = 0,
    val isBest: Boolean = false,
)

data class PersistedTurn(
    val id: String,
    val prompt: String,
    val createdAtMs: Long,
    val lanes: List<PersistedLane>,
)

data class PersistedChat(
    val id: String,
    val title: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val turns: List<PersistedTurn>,
    val pinned: Boolean = false,
)

data class ChatSummary(val id: String, val title: String, val updatedAtMs: Long, val turnCount: Int, val pinned: Boolean = false)

/** Atomic JSON-on-disk chat history store in app-internal storage. */
class ConversationStore(context: Context) {
    private val dir = File(context.applicationContext.filesDir, "chats").apply { mkdirs() }
    private val gson = Gson()

    fun listSummaries(): List<ChatSummary> =
        (dir.listFiles { f -> f.extension == "json" }?.toList() ?: emptyList())
            .mapNotNull { f ->
                runCatching {
                    val chat = gson.fromJson(f.readText(), PersistedChat::class.java)
                    ChatSummary(chat.id, chat.title, chat.updatedAtMs, chat.turns.size, chat.pinned == true)
                }.getOrNull()
            }
            .sortedWith(compareByDescending<ChatSummary> { it.pinned == true }.thenByDescending { it.updatedAtMs })

    fun load(id: String): PersistedChat? {
        val f = File(dir, "$id.json")
        if (!f.exists()) return null
        return runCatching { gson.fromJson(f.readText(), PersistedChat::class.java) }.getOrNull()
    }

    fun save(chat: PersistedChat) {
        val f = File(dir, "${chat.id}.json")
        val tmp = File(dir, "${chat.id}.json.tmp")
        tmp.writeText(gson.toJson(chat), Charsets.UTF_8)
        if (f.exists()) f.delete()
        tmp.renameTo(f)
    }

    fun delete(id: String) {
        File(dir, "$id.json").delete()
    }

    fun search(query: String): List<ChatSummary> {
        val q = query.trim().ifBlank { return listSummaries() }
        return listSummaries().filter { summary ->
            if (summary.title.contains(q, ignoreCase = true)) return@filter true
            val chat = load(summary.id) ?: return@filter false
            chat.turns.any { t ->
                t.prompt.contains(q, ignoreCase = true) || t.lanes.any { l -> l.text.contains(q, ignoreCase = true) }
            }
        }
    }

    fun setPinned(id: String, pinned: Boolean) {
        val chat = load(id) ?: return
        save(chat.copy(pinned = pinned, updatedAtMs = chat.updatedAtMs))
    }

    fun rename(id: String, newTitle: String) {
        val t = newTitle.trim()
        if (t.isBlank()) return
        val chat = load(id) ?: return
        save(chat.copy(title = t))
    }
}
