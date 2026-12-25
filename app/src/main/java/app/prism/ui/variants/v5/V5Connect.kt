package app.prism.ui.variants.v5

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.ProviderMark
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.ui.theme.plex

/**
 * Connect page in the v5 grammar: the same tonal ribbons, now wrapping provider
 * accounts. Connected providers expose model chips and Disconnect; the
 * disconnected provider carries a primary glass sign-in pill plus an API key
 * fallback. A floating glass back button sits at the top start.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun GlassScope.V5Connect(
    data: VariantData,
    callbacks: VariantCallbacks,
) {
    val scheme = MaterialTheme.colorScheme
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var openIds by remember { mutableStateOf(V5Providers.toSet()) }
    var keyOpenIds by remember { mutableStateOf(emptySet<ProviderId>()) }
    var apiKeys by remember { mutableStateOf(mapOf<ProviderId, String>()) }
    var models by remember(data.connections) {
        mutableStateOf(data.connections.associate { it.provider to it.modelId })
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = navBottom + 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Clears the floating back button above the heading.
            Spacer(Modifier.height(56.dp))
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = "Connections",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Choose which accounts Prism asks. Questions go straight from this device to each provider.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            data.connections.forEach { connection ->
                val open = connection.provider in openIds
                val keyOpen = connection.provider in keyOpenIds
                ConnectionRibbon(
                    connection = connection,
                    open = open,
                    onToggleOpen = {
                        openIds = if (open) openIds - connection.provider else openIds + connection.provider
                    },
                    selectedModel = models[connection.provider] ?: connection.modelId,
                    onSelectModel = { model ->
                        models = models + (connection.provider to model)
                        callbacks.onModelChange(connection.provider, model)
                    },
                    keyOpen = keyOpen,
                    onToggleKey = {
                        keyOpenIds = if (keyOpen) keyOpenIds - connection.provider else keyOpenIds + connection.provider
                    },
                    apiKey = apiKeys[connection.provider].orEmpty(),
                    onApiKeyChange = { apiKeys = apiKeys + (connection.provider to it) },
                    onSaveKey = {
                        val key = apiKeys[connection.provider].orEmpty().trim()
                        if (key.isNotEmpty()) callbacks.onSaveApiKey(connection.provider, key)
                    },
                    onSignIn = { callbacks.onSignInOAuth(connection.provider) },
                    onDisconnect = { callbacks.onDisconnect(connection.provider) },
                )
            }

            SubscriptionNote()
        }

        GlassIconButton(
            onClick = callbacks.onBackFromConnect,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 12.dp, top = 8.dp),
            size = GlassButtonSize.Medium,
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back to comparison",
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun GlassScope.ConnectionRibbon(
    connection: ProviderConnection,
    open: Boolean,
    onToggleOpen: () -> Unit,
    selectedModel: String,
    onSelectModel: (String) -> Unit,
    keyOpen: Boolean,
    onToggleKey: () -> Unit,
    apiKey: String,
    onApiKeyChange: (String) -> Unit,
    onSaveKey: () -> Unit,
    onSignIn: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val provider = connection.provider
    val connected = connection.isConnected

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .clip(V5RibbonShape)
            .background(scheme.surfaceContainerLow),
    ) {
        // Header ribbon: provider mark, name, account summary, state.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerHigh)
                .clickable(role = Role.Button, onClick = onToggleOpen)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProviderMark(provider = provider, size = 20.dp, color = scheme.onSurface)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = provider.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                )
                Text(
                    text = if (connected) {
                        connection.accountLabel.ifBlank { connection.authMethod.label }
                    } else {
                        "Not connected"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (open) "Collapse ${provider.displayName}" else "Expand ${provider.displayName}",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }

        if (open) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            ) {
                if (connected) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        suggestedModels(provider).forEach { model ->
                            val selected = model == selectedModel
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectModel(model) },
                                label = {
                                    Text(
                                        text = model,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = plex),
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = scheme.surfaceContainerHigh,
                                    labelColor = scheme.onSurfaceVariant,
                                    selectedContainerColor = scheme.primaryContainer,
                                    selectedLabelColor = scheme.onPrimaryContainer,
                                    selectedLeadingIconColor = scheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onDisconnect,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, scheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.error),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                            modifier = Modifier.height(40.dp),
                        ) {
                            Text("Disconnect", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Text(
                        text = when (provider) {
                            ProviderId.GEMINI -> "Use your Google account or an API key."
                            ProviderId.CHATGPT -> "Use your ChatGPT account or an API key."
                            ProviderId.CLAUDE -> "Use your Claude account or an API key."
                        

                            ProviderId.DEEPSEEK -> "Paste a DeepSeek API key, or use the embedded DeepSeek web app."},
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    GlassPill(
                        onClick = onSignIn,
                        modifier = Modifier.fillMaxWidth(),
                        height = 56.dp,
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                    ) {
                        ProviderMark(provider = provider, size = 18.dp, color = scheme.onPrimary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = when (provider) {
                                ProviderId.GEMINI -> "Sign in with Google"
                                ProviderId.CHATGPT -> "Sign in with ChatGPT"
                                ProviderId.CLAUDE -> "Sign in with Claude"
                            

                                ProviderId.DEEPSEEK -> "Add API key"},
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onToggleKey)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (keyOpen) "Hide API key" else "Use an API key instead",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = if (keyOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (keyOpen) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = onApiKeyChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("${provider.displayName} API key") },
                            placeholder = { Text("Paste key") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = onToggleKey) {
                                Text("Cancel", color = scheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = onSaveKey,
                                enabled = apiKey.isNotBlank(),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                                modifier = Modifier.height(44.dp),
                            ) {
                                Text("Save key", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionNote() {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = scheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Account sign-in uses each provider's subscription plan, like its official CLI. API keys work too, billed per token.",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}
