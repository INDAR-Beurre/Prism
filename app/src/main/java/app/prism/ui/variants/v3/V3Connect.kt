package app.prism.ui.variants.v3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.prism.core.model.ProviderConnection
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.ui.glass.GlassPill
import app.prism.ui.glass.PrismBackdrop
import app.prism.ui.glass.ProviderMark
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.ui.theme.plex

@Composable
internal fun ConnectContent(
    data: VariantData,
    callbacks: VariantCallbacks,
    modifier: Modifier = Modifier,
) {
    val ordered = remember(data.connections) {
        listOf(ProviderId.CHATGPT, ProviderId.CLAUDE, ProviderId.GEMINI).map { provider ->
            data.connections.firstOrNull { it.provider == provider }
                ?: ProviderConnection(provider = provider)
        }
    }
    val primaryDisconnected = ordered.firstOrNull { !it.isConnected }

    GlassScope(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            PrismBackdrop()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 16.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = callbacks.onBackFromConnect) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                    Text(
                        text = "Connections",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Signing in with an account uses your provider's subscription plan, the same way its official CLI does. An API key is billed separately by the provider.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    ordered.forEach { connection ->
                        ProviderConnectionCard(
                            connection = connection,
                            callbacks = callbacks,
                            showInlineSignIn = !connection.isConnected &&
                                connection.provider != primaryDisconnected?.provider,
                        )
                    }
                }
            }

            // Floating glass CTA for the primary disconnected provider (Gemini in the demo).
            if (primaryDisconnected != null) {
                GlassPill(
                    onClick = { callbacks.onSignInOAuth(primaryDisconnected.provider) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    height = 56.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    ProviderMark(
                        provider = primaryDisconnected.provider,
                        size = 20.dp,
                        color = primaryDisconnected.provider.brandColor,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = signInLabel(primaryDisconnected.provider),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderConnectionCard(
    connection: ProviderConnection,
    callbacks: VariantCallbacks,
    showInlineSignIn: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    var modelExpanded by remember { mutableStateOf(false) }
    var selectedModel by remember(connection.modelId) { mutableStateOf(connection.modelId) }
    var keyExpanded by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf("") }
    val chevronRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (modelExpanded) 180f else 0f,
        label = "modelChevron",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProviderMark(
                    provider = connection.provider,
                    size = 22.dp,
                    color = connection.provider.brandColor,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = connection.provider.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = if (connection.isConnected) connection.authMethod.label else "Not connected",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
                if (connection.isConnected) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Connected",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.primary,
                        )
                    }
                }
            }

            if (connection.isConnected) {
                if (connection.accountLabel.isNotBlank()) {
                    Text(
                        text = connection.accountLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Model",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    val fieldShape = RoundedCornerShape(14.dp)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .clickable { modelExpanded = !modelExpanded },
                        shape = fieldShape,
                        color = scheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedModel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = plex,
                                color = scheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Outlined.ExpandMore,
                                contentDescription = if (modelExpanded) "Collapse models" else "Choose model",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(chevronRotation),
                            )
                        }
                    }
                    if (modelExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            suggestedModels(connection.provider).forEach { model ->
                                val isSelected = model == selectedModel
                                val optionShape = RoundedCornerShape(12.dp)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(optionShape)
                                        .clickable {
                                            selectedModel = model
                                            modelExpanded = false
                                            callbacks.onModelChange(connection.provider, model)
                                        },
                                    shape = optionShape,
                                    color = if (isSelected) scheme.primaryContainer else Color.Transparent,
                                    contentColor = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = model,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = plex,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Selected",
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = scheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { callbacks.onDisconnect(connection.provider) }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Disconnect")
                    }
                }
            } else {
                Text(
                    text = "Sign in with your ${providerAccountName(connection.provider)} account to use your subscription plan, or connect with an API key.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )

                if (showInlineSignIn) {
                    FilledTonalButton(
                        onClick = { callbacks.onSignInOAuth(connection.provider) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ProviderMark(
                            provider = connection.provider,
                            size = 18.dp,
                            color = connection.provider.brandColor,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(signInLabel(connection.provider))
                    }
                }

                TextButton(
                    onClick = { keyExpanded = !keyExpanded },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (keyExpanded) "Hide API key" else "Use API key instead")
                }

                if (keyExpanded) {
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("API key") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = {
                                keyExpanded = false
                                apiKey = ""
                            },
                        ) {
                            Text("Cancel")
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                callbacks.onSaveApiKey(connection.provider, apiKey.trim())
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

private fun signInLabel(provider: ProviderId): String = when (provider) {
    ProviderId.GEMINI -> "Sign in with Google"
    ProviderId.CHATGPT -> "Sign in with ChatGPT"
    ProviderId.CLAUDE -> "Sign in with Claude"


    ProviderId.DEEPSEEK -> "Add API key"}

private fun providerAccountName(provider: ProviderId): String = when (provider) {
    ProviderId.GEMINI -> "Google"
    ProviderId.CHATGPT -> "ChatGPT"
    ProviderId.CLAUDE -> "Claude"


    ProviderId.DEEPSEEK -> "DeepSeek"}
