@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package app.prism.ui.studio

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.prism.core.features.AnswerInsights
import app.prism.core.features.BlindLabeler
import app.prism.core.features.PromptTemplates
import app.prism.core.model.ProviderId
import app.prism.core.model.suggestedModels
import app.prism.data.store.ChatSummary
import app.prism.ui.glass.MarkdownText
import app.prism.ui.glass.ProviderMark
import app.prism.ui.glass.formatSeconds
import app.prism.ui.variant.FeatureCallbacks
import app.prism.ui.variant.FeatureUiState
import app.prism.ui.variant.VariantCallbacks
import app.prism.ui.variant.VariantData
import dev.supergooey.materialglass.ui.theme.plex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Combined host: renders all Prism 2.0 bottom sheets whenever their state flags are open. */
@Composable
fun StudioSheets(data: VariantData, callbacks: VariantCallbacks) {
    val fx = callbacks.fx
    val features = data.features
    if (features.judge.open) {
        JudgeSheet(features = features, data = data, callbacks = callbacks, fx = fx)
    }
    if (features.insightsOpen) {
        InsightsSheet(lanes = data.lanes, blindMode = features.blindMode, labels = features.blindLabels, fx = fx)
    }
    if (features.templatesOpen) {
        TemplatesSheet(templates = data.templates.ifEmpty { PromptTemplates.curated }, fx = fx)
    }
    if (features.historyOpen) {
        HistorySheet(history = features.historyResults ?: data.history, allHistory = data.history, currentChatId = data.currentChatId, features = features, fx = fx)
    }
    if (features.editPromptOpen) {
        EditPromptSheet(initialPrompt = data.prompt, contextMemory = features.contextMemory, fx = fx)
    }
}

@Composable
private fun SheetHeader(title: String, subtitle: String? = null, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Feature 2: AI Judge & Synthesize sheet (blind A/B/C scoring + combined best answer). */
@Composable
fun JudgeSheet(features: FeatureUiState, data: VariantData, callbacks: VariantCallbacks, fx: FeatureCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val judge = features.judge
    val labels = features.blindLabels
    val connected = data.connections.filter { it.isConnected }.map { it.provider }
    val usable = ProviderId.entries.filter { it in data.enabledProviders && (it in connected || data.demoMode) }
    var chosen by remember(judge.open) { mutableStateOf<ProviderId?>(usable.firstOrNull { it in connected } ?: usable.firstOrNull()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = fx.onCloseJudge, sheetState = sheetState, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeader(
                title = "Judge & synthesize",
                subtitle = if (judge.isDemo) "Demo judge · offline sample" else "Impartial blind scoring of A / B / C + best combined answer",
                onClose = fx.onCloseJudge,
            )
            if (usable.isNotEmpty()) {
                Text("Judge model", style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    usable.forEach { p ->
                        val isSel = chosen == p
                        Surface(
                            color = if (isSel) scheme.primary else scheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(36.dp).clip(RoundedCornerShape(50)).clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.RadioButton,
                            ) { chosen = p },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ProviderMark(p, size = 16.dp, color = if (isSel) scheme.onPrimary else p.brandColor)
                                Text(if (p in connected) p.displayName else "${p.displayName} (demo)", style = MaterialTheme.typography.labelMedium, color = if (isSel) scheme.onPrimary else scheme.onSurface)
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = { fx.onRunJudge(chosen) },
                    enabled = !judge.running && usable.isNotEmpty(),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.heightIn(min = 46.dp),
                ) {
                    Icon(if (judge.text.isBlank()) Icons.Filled.PlayArrow else Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (judge.running) "Judging…" else if (judge.text.isBlank()) "Run judge" else "Run again")
                }
                if (judge.text.isNotBlank() && !judge.running) {
                    OutlinedButton(onClick = { callbacks.onCopy(judge.text) }, shape = RoundedCornerShape(24.dp), modifier = Modifier.heightIn(min = 46.dp)) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                }
            }
            if (judge.running) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth(), color = scheme.primary, trackColor = scheme.surfaceContainerHighest)
            }
            judge.error?.let { Text(it, color = scheme.error, style = MaterialTheme.typography.bodyMedium) }
            if (judge.text.isNotBlank()) {
                MarkdownText(
                    markdown = judge.text,
                    onCopyCode = { callbacks.onCopy(it) },
                    showCursor = judge.running,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            } else if (!judge.running) {
                Text(
                    "The judge scores anonymous responses A, B, C on accuracy, usefulness, and clarity, then writes one synthesized best answer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Feature 3: Common Ground & Unique Points insights sheet. */
@Composable
fun InsightsSheet(lanes: List<app.prism.core.model.LaneUi>, blindMode: Boolean, labels: Map<ProviderId, String>, fx: FeatureCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val insights = remember(lanes, blindMode, labels) { AnswerInsights.analyze(lanes) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = fx.onToggleInsights, sheetState = sheetState, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeader(title = "Answer insights", subtitle = "Deterministic term analysis on device — not a semantic claim check", onClose = fx.onToggleInsights)
            InsightsStrip(lanes = lanes, blindMode = blindMode, labels = labels, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** Feature 13: Prompt Template library + save custom template. */
@Composable
fun TemplatesSheet(templates: List<app.prism.core.features.PromptTemplate>, fx: FeatureCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newTitle by remember { mutableStateOf("") }
    var newBody by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = fx.onToggleTemplates, sheetState = sheetState, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SheetHeader(title = "Prompt templates", subtitle = "Tap to drop a structured prompt into the composer", onClose = fx.onToggleTemplates)
            templates.forEach { t ->
                Surface(color = scheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(role = Role.Button) { fx.onUseTemplate(t.id) }) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(t.title, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                                if (t.isCustom) Text("custom", style = MaterialTheme.typography.labelSmall.copy(fontFamily = plex), color = scheme.primary)
                            }
                            Text(t.subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (t.isCustom) {
                            IconButton(onClick = { fx.onDeleteTemplate(t.id) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete template", tint = scheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = scheme.outlineVariant)
            if (showNew) {
                Text("Save current prompt as a template", style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = newBody, onValueChange = { newBody = it }, label = { Text("Prompt body") }, minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { fx.onSaveTemplate(newTitle, newBody); newTitle = ""; newBody = ""; showNew = false }, enabled = newTitle.isNotBlank() && newBody.isNotBlank()) { Text("Save template") }
                    TextButton(onClick = { showNew = false }) { Text("Cancel") }
                }
            } else {
                OutlinedButton(onClick = { showNew = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) { Text("New custom template") }
            }
        }
    }
}

/** Feature 15: History sheet with search, pin, rename, delete confirm. */
@Composable
fun HistorySheet(history: List<ChatSummary>, allHistory: List<ChatSummary>, currentChatId: String?, features: FeatureUiState, fx: FeatureCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var renameTarget by remember { mutableStateOf<ChatSummary?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<ChatSummary?>(null) }
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    ModalBottomSheet(onDismissRequest = fx.onToggleHistory, sheetState = sheetState, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SheetHeader(title = "Saved conversations", subtitle = "Search, pin, rename, or reopen past comparisons", onClose = fx.onToggleHistory)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = features.historyQuery,
                    onValueChange = { fx.onHistorySearch(it) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Search prompts and answers") },
                    shape = RoundedCornerShape(16.dp),
                )
                Button(onClick = { fx.onOpenNewChat() }, shape = RoundedCornerShape(20.dp), modifier = Modifier.heightIn(min = 48.dp)) { Text("New") }
            }
            if (history.isEmpty()) {
                Text("No saved conversations yet.", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            } else {
                history.forEach { item ->
                    Surface(
                        color = if (item.id == currentChatId) scheme.secondaryContainer else scheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).clickable(role = Role.Button) { fx.onSelectChat(item.id) }) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (item.pinned) Icon(Icons.Filled.Star, contentDescription = "Pinned", tint = scheme.primary, modifier = Modifier.size(13.dp))
                                        Text(item.title, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        "${item.turnCount} turn${if (item.turnCount == 1) "" else "s"} · ${fmt.format(Date(item.updatedAtMs))}",
                                        style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { fx.onTogglePinChat(item.id) }) {
                                    Icon(if (item.pinned) Icons.Filled.Star else Icons.Outlined.BookmarkBorder, contentDescription = if (item.pinned) "Unpin" else "Pin", tint = if (item.pinned) scheme.primary else scheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { renameTarget = item; renameText = item.title }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Rename", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = item }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = scheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename conversation") },
            text = { OutlinedTextField(value = renameText, onValueChange = { renameText = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = { fx.onRenameChat(target.id, renameText); renameTarget = null }, enabled = renameText.isNotBlank()) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } },
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete saved conversation?") },
            text = { Text("This removes \"${target.title}\" and all its model answers from this device.") },
            confirmButton = {
                TextButton(onClick = { fx.onDeleteChatConfirmed(target.id); deleteTarget = null }) { Text("Delete", color = scheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
        )
    }
}

/** Feature 14: Edit Prompt & Fork sheet with Remember-history switch. */
@Composable
fun EditPromptSheet(initialPrompt: String, contextMemory: Boolean, fx: FeatureCallbacks) {
    val scheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var edited by remember(initialPrompt) { mutableStateOf(initialPrompt) }

    ModalBottomSheet(onDismissRequest = fx.onToggleEditPrompt, sheetState = sheetState, containerColor = scheme.surfaceContainerLow) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeader(title = "Edit prompt & fork", subtitle = "Rewrite the question and start a fresh branch from here", onClose = fx.onToggleEditPrompt)
            OutlinedTextField(
                value = edited,
                onValueChange = { edited = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                label = { Text("Question") },
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Remember earlier turns", style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
                    Text("When off, all three models start clean with just this edited question", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
                Switch(checked = contextMemory, onCheckedChange = { fx.onToggleContextMemory() })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { fx.onSubmitEditedPrompt(edited.trim(), contextMemory) },
                    enabled = edited.isNotBlank(),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.heightIn(min = 46.dp),
                ) { Text("Fork & send") }
                TextButton(onClick = fx.onToggleEditPrompt) { Text("Cancel") }
            }
        }
    }
}
