package app.prism.data.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** RFC 7636 PKCE (S256) helpers and URL-safe random tokens. */
object Pkce {
    private val random = SecureRandom()

    fun randomUrlSafe(byteCount: Int = 32): String {
        val bytes = ByteArray(byteCount)
        random.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun generateVerifier(): String = randomUrlSafe(32)

    fun challengeS256(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
    }

    /**
     * Accepts many paste formats users end up with after a browser OAuth redirect:
     * a full URL (`http://.../?code=...&state=...`), a query string (`code=...&state=...`),
     * Anthropic's `code#state` format, or a bare code. Returns `code` and optional `state`.
     */
    fun parseAuthorizationInput(input: String): Pair<String?, String?> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null to null
        try {
            if (trimmed.contains("://")) {
                val uri = java.net.URI(trimmed)
                val query = uri.rawQuery
                if (query != null) {
                    val params = parseQuery(query)
                    val code = params["code"]
                    if (code != null) return code to params["state"]
                }
                if (uri.fragment?.isNotBlank() == true) {
                    val f = uri.fragment!!
                    val code = f.substringBefore("#")
                    val state = f.substringAfter("#", "").ifBlank { null }
                    if (code.isNotBlank()) return code to state
                }
            }
        } catch (_: Exception) {
            // fall through to string parsing
        }
        if (trimmed.contains("code=")) {
            val q = trimmed.substringAfter("?", trimmed)
            val params = parseQuery(q)
            params["code"]?.let { return it to params["state"] }
        }
        if (trimmed.contains("#") && !trimmed.contains(" ")) {
            val code = trimmed.substringBefore("#")
            val state = trimmed.substringAfter("#", "").ifBlank { null }
            return code to state
        }
        if (!trimmed.contains(" ") && !trimmed.contains("/")) return trimmed to null
        return null to null
    }

    fun parseQuery(query: String): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        for (part in query.split("&")) {
            if (part.isBlank()) continue
            val k = part.substringBefore("=", "")
            val v = part.substringAfter("=", "")
            if (k.isNotBlank()) {
                map[urlDecode(k)] = urlDecode(v)
            }
        }
        return map
    }

    fun urlEncode(s: String): String =
        java.net.URLEncoder.encode(s, Charsets.UTF_8.name()).replace("+", "%20")

    private fun urlDecode(s: String): String =
        java.net.URLDecoder.decode(s, Charsets.UTF_8.name())
}
