package app.prism.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.prism.OAuthPhase
import app.prism.OAuthUiState
import app.prism.core.model.ProviderId
import app.prism.ui.glass.ProviderMark

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun OAuthSheet(
    state: OAuthUiState,
    onOpenUrl: (String) -> Unit,
    onSubmitCode: (String) -> Unit,
    onSwitchCopyCode: (ProviderId) -> Unit,
    onRetry: (ProviderId, Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    var pasted by rememberSaveable { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onCancel,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProviderMark(provider = state.provider, size = 24.dp)
                Text(
                    text = "Sign in with " + when (state.provider) { ProviderId.GEMINI -> "Google"; ProviderId.CHATGPT -> "ChatGPT"; ProviderId.CLAUDE -> "Claude"; ProviderId.DEEPSEEK -> "DeepSeek" },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Close sign-in", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            when (state.phase) {
                OAuthPhase.WAITING -> {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                OAuthPhase.EXCHANGING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Text("Exchanging code securely…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OAuthPhase.ERROR -> Unit
            }

            Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.phase == OAuthPhase.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.phase != OAuthPhase.EXCHANGING) {
                Text("Authorization code or final redirect URL", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = pasted,
                    onValueChange = { pasted = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (state.provider == ProviderId.CLAUDE && state.copyCodeOnly) "code#state or code" else "Paste URL or code here") },
                    singleLine = true,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = { onSubmitCode(pasted) },
                        enabled = pasted.isNotBlank(),
                    ) { Text("Complete sign-in") }
                    OutlinedButton(onClick = { onOpenUrl(state.authUrl) }) {
                        Text("Open browser")
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "PKCE + state verification. Tokens are encrypted with Android Keystore and never leave this device except to ${state.provider.displayName}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.provider == ProviderId.CLAUDE && !state.copyCodeOnly) {
                TextButton(onClick = { onSwitchCopyCode(state.provider) }) {
                    Text("Switch to copy-code login (works in any browser)")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCancel) { Text("Cancel") }
                if (state.phase == OAuthPhase.ERROR) {
                    Button(onClick = { onRetry(state.provider, state.copyCodeOnly) }) { Text("Try again") }
                }
            }
        }
    }
}
