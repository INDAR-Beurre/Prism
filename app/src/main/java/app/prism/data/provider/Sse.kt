package app.prism.data.provider

import okio.BufferedSource

data class SseEvent(val event: String?, val data: String)

/**
 * Spec-compliant Server-Sent Events reader over an Okio BufferedSource:
 * - multi-line `data:` fields joined by '\n'
 * - `event:` type field (optional)
 * - ignores comment lines starting with `:` and unknown fields
 * - flushes on blank line, and flushes trailing buffer at EOF
 * Pure JVM logic — fully unit-testable.
 */
object Sse {
    suspend fun read(source: BufferedSource, onEvent: suspend (SseEvent) -> Unit): Boolean {
        val dataLines = mutableListOf<String>()
        var eventName: String? = null

        suspend fun dispatch(): Boolean {
            if (dataLines.isEmpty()) {
                eventName = null
                return false
            }
            val data = dataLines.joinToString("\n")
            dataLines.clear()
            val ev = SseEvent(eventName, data)
            eventName = null
            if (data.trim() == "[DONE]") return true
            onEvent(ev)
            return false
        }

        while (!source.exhausted()) {
            val line = source.readUtf8Line()
            if (line == null) break
            if (line.isEmpty() || line == "\r") {
                if (dispatch()) return true
                continue
            }
            if (line.startsWith(":")) continue // heartbeat comment
            val field: String
            var value: String
            val colon = line.indexOf(':')
            if (colon >= 0) {
                field = line.substring(0, colon)
                value = line.substring(colon + 1)
                if (value.startsWith(" ")) value = value.substring(1)
            } else {
                field = line
                value = ""
            }
            when (field) {
                "data" -> dataLines.add(value)
                "event" -> eventName = value
                else -> Unit
            }
        }
        dispatch()
        return true
    }
}
