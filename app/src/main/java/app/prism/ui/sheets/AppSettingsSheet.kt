package app.prism.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.LocalIndication
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.prism.data.store.ChatSummary
import app.prism.PrismUiState
import app.prism.ThemeConfig
import app.prism.ui.theme.PrismSeeds
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsSheet(
    state: PrismUiState,
    onClose: () -> Unit,
    onThemeChange: (ThemeConfig) -> Unit,
    onDemoToggle: (Boolean) -> Unit,
    onSystemPromptChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onOpenConnect: () -> Unit,
) {
    var promptDraft by remember(state.systemPrompt) { mutableStateOf(state.systemPrompt) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingDelete by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Prism settings",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            )

            Text("Appearance", style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("System", "Light", "Dark").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = state.theme.darkModePref == idx,
                        onClick = { onThemeChange(state.theme.copy(darkModePref = idx)) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    ) { Text(label) }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrismSeeds.forEachIndexed { idx, c ->
                    val selected = !state.theme.useWallpaper && state.theme.seedIndex == idx
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .semantics {
                                role = Role.RadioButton
                                contentDescription = "Accent color palette ${idx + 1}"
                                this.selected = selected
                            }
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = LocalIndication.current,
                            ) { onThemeChange(state.theme.copy(seedIndex = idx, useWallpaper = false)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .then(
                                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier,
                                ),
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Use wallpaper colors (Material You)", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = state.theme.useWallpaper, onCheckedChange = { onThemeChange(state.theme.copy(useWallpaper = it)) })
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Expressive palette style", style = MaterialTheme.typography.bodyLarge)
                    Text("Tonal Spot is calmest; Expressive spreads hues further", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.theme.styleIndex == 1, onCheckedChange = { onThemeChange(state.theme.copy(styleIndex = if (it) 1 else 0)) })
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Demo mode (offline samples)", style = MaterialTheme.typography.bodyLarge)
                    Text("Streams clearly labeled sample answers for unconnected providers so you can test layouts and flows without keys.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.demoMode, onCheckedChange = onDemoToggle)
            }

            Text("Shared instructions for all three models", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = promptDraft,
                onValueChange = { promptDraft = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { onSystemPromptChange(promptDraft) }, enabled = promptDraft != state.systemPrompt) {
                    Text("Save instructions")
                }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
            androidx.compose.material3.OutlinedButton(
                onClick = { onOpenConnect(); onClose() },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Manage accounts, models & targets")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Saved conversations", style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = { onNewChat(); onClose() }) { Text("New chat") }
            }
            if (state.history.isEmpty()) {
                Text("No saved conversations yet. Send a question to all three models to start.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                state.history.take(20).forEach { item: ChatSummary ->
                    Surface(
                        color = if (item.id == state.chatId) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(item.id); onClose() },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                                Text(
                                    "${item.turnCount} turn${if (item.turnCount == 1) "" else "s"} · ${fmt.format(Date(item.updatedAtMs))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { pendingDelete = item.id }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { targetId ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete saved conversation?") },
            text = { Text("This removes the conversation and all its model answers from this device.") },
            confirmButton = {
                TextButton(onClick = { onDeleteChat(targetId); pendingDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}
