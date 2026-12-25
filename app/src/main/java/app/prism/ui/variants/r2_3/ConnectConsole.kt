@file:OptIn(ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.ProviderUsage
import app.prism.core.model.AuthMethod
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.ProviderMark
import app.prism.ui.studio.GlassTopBar
import app.prism.ui.studio.StudioIconAction
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.ui.theme.plex

@Composable
internal fun GlassScope.ConnectConsole(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }
    val fx = callbacks.fx

    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(onClick = callbacks.onBackFromConnect, size = GlassButtonSize.Small, tintAlpha = 0.62f) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", modifier = Modifier.size(18.dp))
            }
            GlassTopBar(
                title = "Provider console",
                subtitle = "$connectedCount of ${connections.size} connected",
                modifier = Modifier.weight(1f),
                actions = {
                    StudioIconAction(onClick = callbacks.onOpenSettings, contentDescription = "Settings", tint = scheme.onPrimaryContainer) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    }
                },
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            connections.forEach { connection ->
                ProviderConsoleBlock(
                    connection = connection,
                    included = connection.provider in data.enabledProviders,
                    usage = data.features.usageStats[connection.provider],
                    callbacks = callbacks,
                )
            }

            Surface(color = scheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Demo mode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Streams clearly labeled offline sample answers for unconnected models.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Haptic feedback", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Light tick on lens, pulse tile, and blind-mode actions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = data.features.hapticsEnabled, onCheckedChange = { fx.onToggleHaptics() })
                    }
                }
            }

            Text(
                text = "Account sign-in uses your provider subscription plan through its official OAuth flow (the same mechanism its official CLI uses); plan limits and terms apply. API keys are billed per token by the provider. Credentials stay encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            Spacer(Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            GlassPill(
                onClick = callbacks.onBackFromConnect,
                modifier = Modifier.fillMaxWidth(),
                height = 52.dp,
                tintAlpha = 0.62f,
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Done", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun ProviderConsoleBlock(
    connection: ProviderConnection,
    included: Boolean,
    usage: ProviderUsage?,
    callbacks: VariantCallbacks,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var customExpanded by remember(provider) { mutableStateOf(false) }
    var confirmDisconnect by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }
    var customModel by remember(provider) { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (connected) scheme.surfaceContainer else scheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = provider, size = 24.dp, color = provider.brandColor)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = provider.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                    )
                    Text(
                        text = connectionStatusLine(connection),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp),
                        color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                    )
                }
                if (connected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(10.dp))

            if (connected) {
                if (connection.accountLabel.isNotBlank()) {
                    Text(connection.accountLabel, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                }
                if (usage != null) {
                    Text(
                        text = "${usage.requests} requests · ${"%.1f".format(usage.avgTokensPerSec)} tok/s avg",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.5.sp, letterSpacing = 0.sp),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Include in next question", style = MaterialTheme.typography.bodySmall, color = scheme.onSurface, modifier = Modifier.weight(1f))
                    Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
                }
                Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                FriendlyModelChips(provider, connection.modelId) { callbacks.onModelChange(provider, it) }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = { callbacks.onTestConnection(provider) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text("Test connection", style = MaterialTheme.typography.labelLarge) }
                    TextButton(
                        onClick = { customExpanded = !customExpanded },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelLarge) }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { confirmDisconnect = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) { Text("Disconnect", style = MaterialTheme.typography.labelLarge, color = scheme.error) }
                }
                AnimatedVisibility(visible = customExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = customModel,
                            onValueChange = { customModel = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("Model ID (e.g. ${suggestedModels(provider).first()})", style = MaterialTheme.typography.bodySmall) },
                            shape = RoundedCornerShape(14.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (customModel.isNotBlank()) {
                                    callbacks.onModelChange(provider, customModel.trim())
                                    customModel = ""
                                    customExpanded = false
                                }
                            },
                            enabled = customModel.isNotBlank(),
                        ) { Text("Set") }
                    }
                }
                ApiKeyExpander(
                    provider = provider,
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    expanded = keyExpanded,
                    onToggle = { keyExpanded = !keyExpanded },
                    onSave = {
                        callbacks.onSaveApiKey(provider, apiKey.trim())
                        apiKey = ""
                        keyExpanded = false
                    },
                    label = "Use API key instead",
                )
            } else {
                Text(
                    text = when (provider) {
                        ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."
                        ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
                        ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."
                    

                        ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."},
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { callbacks.onSignInOAuth(provider) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(signInLabel(provider), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                }
                Spacer(Modifier.height(4.dp))
                ApiKeyExpander(
                    provider = provider,
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    expanded = keyExpanded,
                    onToggle = { keyExpanded = !keyExpanded },
                    onSave = {
                        callbacks.onSaveApiKey(provider, apiKey.trim())
                        apiKey = ""
                        keyExpanded = false
                    },
                    label = "Use API key instead",
                )
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${provider.displayName}?") },
            text = { Text("Removes this account's saved credentials from this device. You can sign in again anytime.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDisconnect = false
                    callbacks.onDisconnect(provider)
                }) { Text("Disconnect", color = scheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ApiKeyExpander(
    provider: ProviderId,
    value: String,
    onValueChange: (String) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSave: () -> Unit,
    label: String,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = label,
                onClick = onToggle,
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
        Icon(
            imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
    AnimatedVisibility(visible = expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                label = { Text("API key") },
                placeholder = { Text(apiKeyHint(provider)) },
            )
            Text(
                text = "Get a key at ${apiKeyDomain(provider)}",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    onValueChange("")
                    onToggle()
                }) { Text("Cancel") }
                Spacer(Modifier.width(6.dp))
                Button(onClick = onSave, enabled = value.isNotBlank()) { Text("Save key") }
            }
        }
    }
}

@Composable
private fun FriendlyModelChips(provider: ProviderId, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val models = remember(provider, selected) {
        val base = suggestedModels(provider)
        if (selected.isNotBlank() && selected !in base) base + selected else base
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        models.forEach { model ->
            val isSelected = model == selected
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor)
                    .heightIn(min = 38.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use model ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = chipContent, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = friendlyModel(model),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = chipContent,
                    maxLines = 1,
                )
            }
        }
    }
}

internal fun friendlyModel(model: String): String {
    val raw = model.trim()
    if (raw.isEmpty()) return "—"
    return when {
        raw.startsWith("gpt-", ignoreCase = true) -> "GPT-" + titleCaseParts(raw.substring(4))
        raw.startsWith("claude-", ignoreCase = true) -> "Claude " + titleCaseParts(raw.substring(7))
        raw.startsWith("gemini-", ignoreCase = true) -> "Gemini " + titleCaseParts(raw.substring(7))
        else -> raw
    }
}

private fun titleCaseParts(value: String): String {
    val rawParts = value.split('-', '_').filter { it.isNotBlank() }
    val merged = mutableListOf<String>()
    for (part in rawParts) {
        val last = merged.lastOrNull()
        if (last != null && last.all { it.isDigit() } && part.all { it.isDigit() }) {
            merged[merged.lastIndex] = "$last.$part"
        } else {
            merged.add(part)
        }
    }
    return merged.joinToString(" ") { part ->
        part.split('.').joinToString(".") { seg ->
            if (seg.isEmpty()) seg else seg.replaceFirstChar { c -> if (c.isLowerCase()) c.uppercaseChar() else c }
        }
    }
}

private fun connectionStatusLine(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

private fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

private fun apiKeyHint(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "sk-…"
    ProviderId.CLAUDE -> "sk-ant-…"
    ProviderId.GEMINI -> "AIza…"

    ProviderId.DEEPSEEK -> "sk-…"}

private fun apiKeyDomain(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "platform.openai.com/api-keys"
    ProviderId.CLAUDE -> "console.anthropic.com/settings/keys"
    ProviderId.GEMINI -> "aistudio.google.com/apikey"

    ProviderId.DEEPSEEK -> "platform.deepseek.com/api_keys"}
