package app.prism.data.security

import android.content.Context
import app.prism.core.model.AuthMethod
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import com.google.gson.Gson

data class StoredOAuth(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMs: Long,
    val clientId: String = "",
    val accountId: String = "",
    val projectId: String = "",
    val email: String = "",
    val planLabel: String = "",
)

/** Encrypted-at-rest credential vault and per-provider model/auth preferences. */
class CredentialStore(private val context: Context) {
    private val vault = KeystoreVault(context)
    private val prefs = context.getSharedPreferences("prism_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun installUuid(): String = vault.installUuid()

    fun saveOAuth(provider: ProviderId, credential: StoredOAuth) {
        vault.put("credential_${provider.name}_oauth", gson.toJson(credential))
        prefs.edit().putString("auth_pref_${provider.name}", AuthMethod.OAUTH_SUBSCRIPTION.name).apply()
    }

    fun loadOAuth(provider: ProviderId): StoredOAuth? {
        val json = vault.get("credential_${provider.name}_oauth") ?: return null
        return try { gson.fromJson(json, StoredOAuth::class.java) } catch (_: Exception) { null }
    }

    fun clearOAuth(provider: ProviderId) {
        vault.remove("credential_${provider.name}_oauth")
    }

    fun saveApiKey(provider: ProviderId, key: String) {
        vault.put("credential_${provider.name}_apikey", key.trim())
        prefs.edit().putString("auth_pref_${provider.name}", AuthMethod.API_KEY.name).apply()
    }

    fun loadApiKey(provider: ProviderId): String? = vault.get("credential_${provider.name}_apikey")

    fun clearApiKey(provider: ProviderId) {
        vault.remove("credential_${provider.name}_apikey")
    }

    fun preferredAuth(provider: ProviderId): AuthMethod {
        val raw = prefs.getString("auth_pref_${provider.name}", AuthMethod.NONE.name)
        return try { AuthMethod.valueOf(raw ?: AuthMethod.NONE.name) } catch (_: Exception) { AuthMethod.NONE }
    }

    fun setPreferredAuth(provider: ProviderId, method: AuthMethod) {
        prefs.edit().putString("auth_pref_${provider.name}", method.name).apply()
    }

    fun modelId(provider: ProviderId, auth: AuthMethod? = null): String {
        val effAuth = auth ?: preferredAuth(provider)
        val saved = prefs.getString("model_${provider.name}", null)
        if (!saved.isNullOrBlank()) return saved
        return ProviderConnection.defaultModelFor(provider, effAuth)
    }

    fun setModelId(provider: ProviderId, model: String) {
        prefs.edit().putString("model_${provider.name}", model.trim()).apply()
    }

    fun isConnected(provider: ProviderId): Boolean {
        return when (preferredAuth(provider)) {
            AuthMethod.OAUTH_SUBSCRIPTION -> loadOAuth(provider) != null
            AuthMethod.API_KEY -> !loadApiKey(provider).isNullOrBlank()
            AuthMethod.NONE -> false
        }
    }

    fun connection(provider: ProviderId): ProviderConnection {
        val auth = preferredAuth(provider)
        val oauth = if (auth == AuthMethod.OAUTH_SUBSCRIPTION) loadOAuth(provider) else null
        val apiKey = if (auth == AuthMethod.API_KEY) loadApiKey(provider) else null
        val connected = when (auth) {
            AuthMethod.OAUTH_SUBSCRIPTION -> oauth != null
            AuthMethod.API_KEY -> !apiKey.isNullOrBlank()
            AuthMethod.NONE -> false
        }
        val label = when (auth) {
            AuthMethod.OAUTH_SUBSCRIPTION -> if (oauth != null) {
                val plan = oauth.planLabel.ifBlank { "Subscription" }
                if (oauth.email.isNotBlank()) "${oauth.email} · $plan" else plan
            } else ""
            AuthMethod.API_KEY -> if (!apiKey.isNullOrBlank()) "API key ••••${apiKey.takeLast(4)}" else ""
            AuthMethod.NONE -> ""
        }
        return ProviderConnection(
            provider = provider,
            authMethod = if (connected) auth else AuthMethod.NONE,
            accountLabel = label,
            modelId = modelId(provider, if (connected) auth else AuthMethod.OAUTH_SUBSCRIPTION),
            isConnected = connected,
        )
    }

    fun allConnections(): List<ProviderConnection> =
        ProviderId.entries.map { connection(it) }

    fun disconnect(provider: ProviderId) {
        clearOAuth(provider)
        clearApiKey(provider)
        setPreferredAuth(provider, AuthMethod.NONE)
    }
}
