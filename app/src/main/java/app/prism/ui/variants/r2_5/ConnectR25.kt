@file:OptIn(ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_5

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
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
internal fun GlassScope.ConnectR25(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }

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
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to compare",
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
            GlassTopBar(
                title = "Connections",
                subtitle = "$connectedCount of ${connections.size} connected",
                modifier = Modifier.weight(1f),
                actions = {
                    StudioIconAction(
                        onClick = callbacks.onOpenSettings,
                        contentDescription = "Settings",
                        tint = scheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = scheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                    }
                },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            connections.forEachIndexed { index, connection ->
                ConnectionRibbon(
                    index = index,
                    connection = connection,
                    included = connection.provider in data.enabledProviders,
                    usage = data.features.usageStats[connection.provider],
                    callbacks = callbacks,
                )
            }

            PreferencesRibbon(data = data, callbacks = callbacks)

            Text(
                text = "Account sign-in uses your subscription plan through the provider's official OAuth flow (the same mechanism its official CLI uses); plan limits and terms apply. API keys are billed per token by the provider. Tokens and keys are encrypted with Android Keystore on this device.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            Spacer(Modifier.height(4.dp))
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
private fun ConnectionRibbon(
    index: Int,
    connection: ProviderConnection,
    included: Boolean,
    usage: ProviderUsage?,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected
    var expanded by remember(provider) { mutableStateOf(true) }
    var keyExpanded by remember(provider) { mutableStateOf(false) }
    var customExpanded by remember(provider) { mutableStateOf(false) }
    var confirmDisconnect by remember(provider) { mutableStateOf(false) }
    var apiKey by remember(provider) { mutableStateOf("") }
    var customModel by remember(provider) { mutableStateOf("") }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "r25ConnectChevron$index",
    )

    Surface(
        modifier = modifier.fillMaxWidth().animateContentSize(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        ),
        shape = ribbonShape(index),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainer)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClickLabel = if (expanded) "Collapse ${provider.displayName}" else "Expand ${provider.displayName}",
                    ) { expanded = !expanded }
                    .padding(start = 14.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProviderMark(provider = provider, size = 22.dp, color = provider.brandColor)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = provider.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                    )
                    Text(
                        text = connectionStatusLine(connection),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                        color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (connected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Connected", tint = scheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp).rotate(chevronRotation),
                )
            }
            if (expanded) {
                HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (connected) {
                        if (connection.accountLabel.isNotBlank()) {
                            Text(
                                text = connection.accountLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        if (usage != null) {
                            Text(
                                text = "${usage.requests} request${if (usage.requests == 1) "" else "s"} · ${"%.1f".format(usage.avgTokensPerSec)} tok/s avg",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        IncludeRow(provider = provider, included = included, callbacks = callbacks)
                        Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                        ModelChips(
                            provider = provider,
                            selected = connection.modelId,
                            onSelect = { callbacks.onModelChange(provider, it) },
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            TextButton(
                                onClick = { callbacks.onTestConnection(provider) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 40.dp),
                            ) {
                                Text("Test connection", style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(
                                onClick = { customExpanded = !customExpanded },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 40.dp),
                            ) {
                                Text(if (customExpanded) "Hide custom ID" else "Custom ID", style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(
                                onClick = { keyExpanded = !keyExpanded },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 40.dp),
                            ) {
                                Text(if (keyExpanded) "Hide API key" else "API key", style = MaterialTheme.typography.labelMedium)
                            }
                            TextButton(
                                onClick = { confirmDisconnect = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 40.dp),
                            ) {
                                Text("Disconnect", style = MaterialTheme.typography.labelMedium, color = scheme.error)
                            }
                        }
                    } else {
                        Text(
                            text = providerDescription(provider),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { callbacks.onSignInOAuth(provider) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(26.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = signInLabel(provider),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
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
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Key, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Use API key instead",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IncludeRow(provider = provider, included = included, callbacks = callbacks)
                    }

                    AnimatedVisibility(
                        visible = customExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = customModel,
                                onValueChange = { customModel = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                placeholder = { Text("Custom model ID", style = MaterialTheme.typography.bodySmall) },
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
                            ) {
                                Text("Set")
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = keyExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = apiKey,
                                onValueChange = { apiKey = it },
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
                                TextButton(
                                    onClick = {
                                        apiKey = ""
                                        keyExpanded = false
                                    },
                                ) {
                                    Text("Cancel")
                                }
                                Spacer(Modifier.width(6.dp))
                                Button(
                                    onClick = {
                                        callbacks.onSaveApiKey(provider, apiKey.trim())
                                        apiKey = ""
                                        keyExpanded = false
                                    },
                                    enabled = apiKey.isNotBlank(),
                                ) {
                                    Text("Save key")
                                }
                            }
                        }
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
                TextButton(
                    onClick = {
                        confirmDisconnect = false
                        callbacks.onDisconnect(provider)
                    },
                ) {
                    Text("Disconnect", color = scheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDisconnect = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun IncludeRow(provider: ProviderId, included: Boolean, callbacks: VariantCallbacks) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Include in next question",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).padding(end = 10.dp),
        )
        Switch(
            checked = included,
            onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) },
        )
    }
}

@Composable
private fun ModelChips(
    provider: ProviderId,
    selected: String,
    onSelect: (String) -> Unit,
) {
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
            val bg = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val fg = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .heightIn(min = 36.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use model ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = friendlyModel(model),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PreferencesRibbon(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ribbonShape(3),
        color = scheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    Text("Demo mode", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                    Text(
                        text = "Streams clearly labeled offline sample answers without accounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = data.demoMode,
                    onCheckedChange = callbacks.onDemoModeChange,
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    Text("Haptic feedback", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = scheme.onSurface)
                    Text(
                        text = "Vibration feedback on taps and votes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = data.features.hapticsEnabled,
                    onCheckedChange = { fx.onToggleHaptics() },
                )
            }
        }
    }
}

private fun connectionStatusLine(connection: ProviderConnection): String = when {
    !connection.isConnected -> "Not connected"
    connection.authMethod == AuthMethod.API_KEY -> "Connected · API key"
    else -> "Connected · Account sign-in"
}

private fun providerDescription(provider: ProviderId): String = when (provider) {
    ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
    ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."
    ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."

    ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."}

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
