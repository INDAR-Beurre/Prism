@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.variants.r2_1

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.ProviderUsage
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
import java.util.Locale

@Composable
internal fun GlassScope.ConnectR21(data: VariantData, callbacks: VariantCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val fx = callbacks.fx
    val connections = data.connections
    val connectedCount = connections.count { it.isConnected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(
                onClick = callbacks.onBackFromConnect,
                size = GlassButtonSize.Small,
                tintAlpha = 0.62f,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to compare",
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
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 2.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            connections.sortedBy { it.isConnected }.forEach { connection ->
                ProviderBlockR21(
                    connection = connection,
                    included = connection.provider in data.enabledProviders,
                    usage = data.features.usageStats[connection.provider],
                    callbacks = callbacks,
                )
            }

            Surface(
                color = scheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    ToggleRowR21(
                        title = "Demo mode",
                        subtitle = "Streams clearly labeled offline sample answers for unconnected models.",
                        checked = data.demoMode,
                        onCheckedChange = callbacks.onDemoModeChange,
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                    ToggleRowR21(
                        title = "Haptic feedback",
                        subtitle = "A gentle tick when switching focus and making selections.",
                        checked = data.features.hapticsEnabled,
                        onCheckedChange = { fx.onToggleHaptics() },
                    )
                }
            }

            Text(
                text = BILLING_FOOTNOTE,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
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
                Text(
                    "Done",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun ToggleRowR21(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ProviderBlockR21(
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
        shape = RoundedCornerShape(22.dp),
        color = if (connected) scheme.surfaceContainer else scheme.surfaceContainerHigh,
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                scheme.primaryContainer.copy(alpha = if (connected) 0.18f else 0.08f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProviderMark(provider = provider, size = 24.dp, color = provider.brandColor)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            provider.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface,
                        )
                        Text(
                            connectionStatusR21(connection),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = plex,
                                fontSize = 11.sp,
                            ),
                            color = if (connected) scheme.primary else scheme.onSurfaceVariant,
                        )
                    }
                    if (connected) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Connected",
                            tint = scheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                if (connected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            if (connection.accountLabel.isNotBlank()) {
                                Text(
                                    connection.accountLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                "Include in next question",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant.copy(alpha = 0.85f),
                            )
                        }
                        Switch(
                            checked = included,
                            onCheckedChange = { callbacks.onToggleLaneEnabled(provider, it) },
                        )
                    }
                    if (usage != null && usage.requests > 0) {
                        Text(
                            text = buildString {
                                append("${usage.requests} request${if (usage.requests == 1) "" else "s"}")
                                append(" · ")
                                append(String.format(Locale.US, "%.1f", usage.avgTokensPerSec))
                                append(" tok/s avg · ")
                                append(String.format(Locale.US, "%.1f", usage.avgSeconds))
                                append("s avg")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex, fontSize = 10.sp),
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                    Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    FriendlyModelChipsR21(provider = provider, selected = connection.modelId) {
                        callbacks.onModelChange(provider, it)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { callbacks.onTestConnection(provider) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text("Test", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp))
                        }
                        TextButton(
                            onClick = { customExpanded = !customExpanded },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(if (customExpanded) "Hide ID" else "Custom ID", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp))
                        }
                        TextButton(
                            onClick = { keyExpanded = !keyExpanded },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(if (keyExpanded) "Hide key" else "API key", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp))
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = { confirmDisconnect = true },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text("Disconnect", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = scheme.error)
                        }
                    }
                    AnimatedVisibility(
                        visible = customExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = customModel,
                                onValueChange = { customModel = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = {
                                    Text("Custom model ID", style = MaterialTheme.typography.bodySmall)
                                },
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
                        ApiKeyFieldR21(
                            provider = provider,
                            apiKey = apiKey,
                            onApiKeyChange = { apiKey = it },
                            helper = "Replaces the current sign-in. Get a key at ${apiKeyDomainR21(provider)}",
                            onCancel = {
                                apiKey = ""
                                keyExpanded = false
                            },
                            onSave = {
                                callbacks.onSaveApiKey(provider, apiKey.trim())
                                apiKey = ""
                                keyExpanded = false
                            },
                        )
                    }
                } else {
                    Text(
                        when (provider) {
                            ProviderId.GEMINI -> "Use your Google account (Gemini plan or Code Assist tier) via secure OAuth, or paste an AI Studio API key."
                            ProviderId.CHATGPT -> "Use your ChatGPT Plus/Pro subscription via OpenAI sign-in, or a platform API key."
                            ProviderId.CLAUDE -> "Use your Claude Pro/Max subscription via Anthropic sign-in, or an Anthropic API key."
                        

                            ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."},
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Model", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    FriendlyModelChipsR21(provider = provider, selected = connection.modelId) {
                        callbacks.onModelChange(provider, it)
                    }
                    TextButton(
                        onClick = { callbacks.onTestConnection(provider) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Text("Test connection", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { callbacks.onSignInOAuth(provider) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = RoundedCornerShape(26.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(
                            signInLabelR21(provider),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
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
                                onClickLabel = "Use API key instead",
                            ) { keyExpanded = !keyExpanded }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.Key,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Use API key instead",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            if (keyExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    AnimatedVisibility(
                        visible = keyExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        ApiKeyFieldR21(
                            provider = provider,
                            apiKey = apiKey,
                            onApiKeyChange = { apiKey = it },
                            helper = "Get a key at ${apiKeyDomainR21(provider)}",
                            onCancel = {
                                apiKey = ""
                                keyExpanded = false
                            },
                            onSave = {
                                callbacks.onSaveApiKey(provider, apiKey.trim())
                                apiKey = ""
                                keyExpanded = false
                            },
                        )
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
                TextButton(onClick = { confirmDisconnect = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ApiKeyFieldR21(
    provider: ProviderId,
    apiKey: String,
    onApiKeyChange: (String) -> Unit,
    helper: String,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        OutlinedTextField(
            value = apiKey,
            onValueChange = onApiKeyChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp),
            label = { Text("API key") },
            placeholder = {
                Text(apiKeyHintR21(provider), style = MaterialTheme.typography.bodySmall)
            },
        )
        Text(
            text = helper,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text("Cancel") }
            Spacer(Modifier.width(6.dp))
            Button(onClick = onSave, enabled = apiKey.isNotBlank()) { Text("Save key") }
        }
    }
}

@Composable
private fun FriendlyModelChipsR21(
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
            val chipColor = if (isSelected) scheme.primary else scheme.surfaceContainerHighest
            val chipContent = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor)
                    .heightIn(min = 34.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.RadioButton,
                        onClickLabel = "Use ${friendlyModel(model)}",
                    ) { if (!isSelected) onSelect(model) }
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = chipContent,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = friendlyModel(model),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = chipContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
