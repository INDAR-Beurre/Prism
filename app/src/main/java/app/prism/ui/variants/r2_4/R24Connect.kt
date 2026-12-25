@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_4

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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
internal fun GlassScope.ConnectR24(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val scheme = MaterialTheme.colorScheme
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }
    val disconnected = connections.filter { !it.isConnected }
    val connected = connections.filter { it.isConnected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(
                onClick = callbacks.onBackFromConnect,
                size = GlassButtonSize.Small,
                tintAlpha = 0.62f,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to compare", modifier = Modifier.size(18.dp))
            }
            GlassTopBar(
                title = "Accounts",
                subtitle = "$connectedCount of ${connections.size} connected",
                modifier = Modifier.weight(1f),
                actions = {
                    StudioIconAction(
                        onClick = callbacks.onOpenSettings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(17.dp))
                    }
                },
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val heroDisconnected = disconnected.firstOrNull()
            if (heroDisconnected != null) {
                DisconnectedHeroR24(
                    connection = heroDisconnected,
                    callbacks = callbacks,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            disconnected.drop(1).forEach { connection ->
                DisconnectedSecondaryR24(connection = connection, callbacks = callbacks, modifier = Modifier.fillMaxWidth())
            }

            if (connected.isNotEmpty()) {
                if (connected.size >= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        connected.forEach { connection ->
                            ConnectedSatelliteR24(
                                connection = connection,
                                included = connection.provider in data.enabledProviders,
                                usageRequests = data.features.usageStats[connection.provider]?.requests ?: 0,
                                usageTps = data.features.usageStats[connection.provider]?.avgTokensPerSec ?: 0.0,
                                callbacks = callbacks,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    connected.forEach { connection ->
                        ConnectedSatelliteR24(
                            connection = connection,
                            included = connection.provider in data.enabledProviders,
                            usageRequests = data.features.usageStats[connection.provider]?.requests ?: 0,
                            usageTps = data.features.usageStats[connection.provider]?.avgTokensPerSec ?: 0.0,
                            callbacks = callbacks,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (connections.isEmpty()) {
                Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No providers configured yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    color = scheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text("Demo mode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text("Streams labeled offline samples for unconnected models.", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp), color = scheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Switch(checked = data.demoMode, onCheckedChange = callbacks.onDemoModeChange)
                    }
                }
                Surface(
                    color = scheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text("Haptic feedback", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text("Short tick when voting or promoting a pane.", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp), color = scheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Switch(checked = data.features.hapticsEnabled, onCheckedChange = { fx.onToggleHaptics() })
                    }
                }
            }

            Text(
                text = "Account sign-in uses your provider subscription plan through its official sign-in flow; plan limits and terms apply. API keys are billed per token by the provider. Credentials are encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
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
private fun DisconnectedHeroR24(
    connection: ProviderConnection,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }

    Surface(modifier = modifier, shape = RoundedCornerShape(28.dp), color = scheme.surfaceContainerHigh) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = provider, size = 26.dp, color = provider.brandColor)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                    Text("Not connected", style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 11.sp), color = scheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = providerBlurbR24(provider),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { callbacks.onSignInOAuth(provider) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(signInLabelR24(provider), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = if (keyExpanded) "Hide API key field" else "Use API key instead",
                    ) { keyExpanded = !keyExpanded }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Use API key instead", style = MaterialTheme.typography.labelLarge, color = scheme.onSurface, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            AnimatedVisibility(visible = keyExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("API key") },
                        placeholder = { Text(apiKeyHintR24(provider)) },
                    )
                    Text(
                        text = "Get a key at ${apiKeyDomainR24(provider)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { apiKey = ""; keyExpanded = false }) { Text("Cancel") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { callbacks.onSaveApiKey(provider, apiKey.trim()); apiKey = ""; keyExpanded = false },
                            enabled = apiKey.isNotBlank(),
                            shape = RoundedCornerShape(20.dp),
                        ) { Text("Save key") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisconnectedSecondaryR24(
    connection: ProviderConnection,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }

    Surface(modifier = modifier, shape = RoundedCornerShape(22.dp), color = scheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = provider, size = 22.dp, color = provider.brandColor)
                Spacer(Modifier.width(10.dp))
                Text(provider.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface, modifier = Modifier.weight(1f))
                Text("Not connected", style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex, fontSize = 10.5.sp), color = scheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { callbacks.onSignInOAuth(provider) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(24.dp),
            ) { Text(signInLabelR24(provider), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)) }
            TextButton(onClick = { keyExpanded = !keyExpanded }, modifier = Modifier.heightIn(min = 40.dp)) {
                Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (keyExpanded) "Hide API key" else "Use API key instead", style = MaterialTheme.typography.labelLarge)
            }
            AnimatedVisibility(visible = keyExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("API key") },
                    )
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { apiKey = ""; keyExpanded = false }) { Text("Cancel") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { callbacks.onSaveApiKey(provider, apiKey.trim()); apiKey = ""; keyExpanded = false },
                            enabled = apiKey.isNotBlank(),
                            shape = RoundedCornerShape(20.dp),
                        ) { Text("Save key") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectedSatelliteR24(
    connection: ProviderConnection,
    included: Boolean,
    usageRequests: Int,
    usageTps: Double,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    var customExpanded by remember(provider) { mutableStateOf(false) }
    var customModel by remember(provider) { mutableStateOf("") }
    var confirmDisconnect by remember(provider) { mutableStateOf(false) }

    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = scheme.surfaceContainer) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(provider = provider, size = 20.dp, color = provider.brandColor)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = provider.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(18.dp))
            }
            if (connection.accountLabel.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = connection.accountLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = if (usageRequests > 0) {
                    "$usageRequests req · ${"%.1f".format(usageTps)} tok/s"
                } else {
                    "No usage yet"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 9.5.sp, letterSpacing = 0.sp),
                color = if (usageRequests > 0) scheme.primary else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Text("Model", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(5.dp))
            FriendlyModelChipsR24(provider = provider, selected = connection.modelId) { callbacks.onModelChange(provider, it) }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Include in next question",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = included, onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) })
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                TextButton(
                    onClick = { callbacks.onTestConnection(provider) },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 38.dp),
                ) { Text("Test connection", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp)) }
                TextButton(
                    onClick = { customExpanded = !customExpanded },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 38.dp),
                ) { Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp)) }
                TextButton(
                    onClick = { confirmDisconnect = true },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 38.dp),
                ) { Text("Disconnect", style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp), color = scheme.error) }
            }
            AnimatedVisibility(visible = customExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    OutlinedTextField(
                        value = customModel,
                        onValueChange = { customModel = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Custom model ID", style = MaterialTheme.typography.bodySmall) },
                        shape = RoundedCornerShape(12.dp),
                    )
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { customModel = ""; customExpanded = false }) { Text("Cancel") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                if (customModel.isNotBlank()) {
                                    callbacks.onModelChange(provider, customModel.trim())
                                    customModel = ""
                                    customExpanded = false
                                }
                            },
                            enabled = customModel.isNotBlank(),
                            shape = RoundedCornerShape(18.dp),
                        ) { Text("Set") }
                    }
                }
            }
        }
    }

    if (confirmDisconnect) {
        AlertDialog(
            onDismissRequest = { confirmDisconnect = false },
            title = { Text("Disconnect ${provider.displayName}?") },
            text = { Text("Removes this account's saved credentials from this device. You can sign in again anytime.") },
            confirmButton = {
                TextButton(onClick = { confirmDisconnect = false; callbacks.onDisconnect(provider) }) {
                    Text("Disconnect", color = scheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun FriendlyModelChipsR24(provider: ProviderId, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val models = remember(provider, selected) {
        val base = suggestedModels(provider)
        if (selected.isNotBlank() && selected !in base) base + selected else base
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        models.forEach { model ->
            val isSelected = model == selected
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor)
                    .heightIn(min = 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use model ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = chipContent, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = friendlyModel(model),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = chipContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun providerBlurbR24(provider: ProviderId): String = when (provider) {
    ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure sign-in, or paste an AI Studio API key."
    ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
    ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."


    ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."}

private fun signInLabelR24(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"
    ProviderId.GEMINI -> "Sign in with Google"

    ProviderId.DEEPSEEK -> "Add API key"}

private fun apiKeyHintR24(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "sk-…"
    ProviderId.CLAUDE -> "sk-ant-…"
    ProviderId.GEMINI -> "AIza…"

    ProviderId.DEEPSEEK -> "sk-…"}

private fun apiKeyDomainR24(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "platform.openai.com/api-keys"
    ProviderId.CLAUDE -> "console.anthropic.com/settings/keys"
    ProviderId.GEMINI -> "aistudio.google.com/apikey"

    ProviderId.DEEPSEEK -> "platform.deepseek.com/api_keys"}
