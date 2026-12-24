package app.prism.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.supergooey.materialglass.ui.theme.plex

private sealed interface MdBlock {
    data class Code(val lang: String, val code: String) : MdBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : MdBlock
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class Bullet(val text: String, val number: String? = null) : MdBlock
    data class Para(val text: String) : MdBlock
}

private fun parseBlocks(md: String): List<MdBlock> {
    val lines = md.replace("\r\n", "\n").split("\n")
    val out = mutableListOf<MdBlock>()
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        when {
            line.trimStart().startsWith("```") -> {
                val lang = line.trim().removePrefix("```").trim()
                val buf = StringBuilder()
                i++
                while (i < lines.size && !lines[i].trimStart().startsWith("```")) {
                    if (buf.isNotEmpty()) buf.append('\n')
                    buf.append(lines[i])
                    i++
                }
                i++ // skip closing fence
                out += MdBlock.Code(lang, buf.toString())
            }
            line.trimStart().startsWith("|") && i + 1 < lines.size && lines[i + 1].contains("---") -> {
                fun splitRow(r: String) = r.trim().trim('|').split("|").map { it.trim() }
                val header = splitRow(line)
                i += 2
                val rows = mutableListOf<List<String>>()
                while (i < lines.size && lines[i].trimStart().startsWith("|")) {
                    rows += splitRow(lines[i])
                    i++
                }
                out += MdBlock.Table(header, rows)
            }
            line.startsWith("#") -> {
                val level = line.takeWhile { it == '#' }.length.coerceIn(1, 4)
                out += MdBlock.Heading(level, line.drop(level).trim())
                i++
            }
            line.trimStart().startsWith(">") -> {
                out += MdBlock.Quote(line.trimStart().removePrefix(">").trim())
                i++
            }
            Regex("""^\s*[-*•]\s+.*""").matches(line) -> {
                out += MdBlock.Bullet(line.replace(Regex("""^\s*[-*•]\s+"""), ""))
                i++
            }
            Regex("""^\s*\d+\.\s+.*""").matches(line) -> {
                val m = Regex("""^\s*(\d+)\.\s+(.*)""").find(line)!!
                out += MdBlock.Bullet(m.groupValues[2], m.groupValues[1] + ".")
                i++
            }
            line.isBlank() -> i++
            else -> {
                val buf = StringBuilder(line)
                i++
                while (i < lines.size && lines[i].isNotBlank() &&
                    !lines[i].trimStart().startsWith("```") &&
                    !lines[i].startsWith("#") &&
                    !lines[i].trimStart().startsWith("|") &&
                    !Regex("""^\s*[-*•]\s+.*""").matches(lines[i]) &&
                    !Regex("""^\s*\d+\.\s+.*""").matches(lines[i])
                ) {
                    buf.append(' ').append(lines[i].trim())
                    i++
                }
                out += MdBlock.Para(buf.toString())
            }
        }
    }
    return out
}

internal fun buildInline(text: String, codeBg: Color, accent: Color): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                } else {
                    append(text[i]); i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            background = codeBg,
                            color = accent,
                        ),
                    ) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else {
                    append(text[i]); i++
                }
            }
            text[i] == '*' && !text.startsWith("**", i) -> {
                val end = text.indexOf('*', i + 1)
                if (end > i + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else {
                    append(text[i]); i++
                }
            }
            else -> {
                append(text[i]); i++
            }
        }
    }
}

/**
 * Clean native Compose Markdown renderer for model answers. Content sits on Material You
 * tonal surfaces — never glass (glass floats above scrolling content only).
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    onCopyCode: ((String) -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.onSurface,
    showCursor: Boolean = false,
    highlightQuery: String = "",
    fontScale: Float = 1f,
) {
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    if (fontScale != 1f) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(baseDensity.density, baseDensity.fontScale * fontScale),
        ) {
            MarkdownText(markdown, modifier, onCopyCode, color, showCursor, highlightQuery, 1f)
        }
        return
    }
    val blocks = remember(markdown) { parseBlocks(markdown) }
    val codeBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val accent = MaterialTheme.colorScheme.primary
    val markBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
    val markFg = MaterialTheme.colorScheme.onSurface
    fun hl(a: AnnotatedString): AnnotatedString =
        if (highlightQuery.isBlank()) a else app.prism.core.features.SearchHighlighter.highlight(a, highlightQuery, markBg, markFg)

    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blocks.forEach { b ->
                when (b) {
                    is MdBlock.Heading -> {
                        val style = when (b.level) {
                            1 -> MaterialTheme.typography.titleLarge
                            2 -> MaterialTheme.typography.titleMedium
                            else -> MaterialTheme.typography.titleSmall
                        }
                        Text(
                            text = hl(buildInline(b.text, codeBg, accent)),
                            style = style.copy(fontWeight = FontWeight.Bold),
                            color = color,
                        )
                    }
                    is MdBlock.Para -> Text(
                        text = hl(buildInline(b.text + if (showCursor) " ▍" else "", codeBg, accent)),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                        color = color,
                    )
                    is MdBlock.Bullet -> Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = b.number ?: "•",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(if (b.number != null) 24.dp else 18.dp),
                        )
                        Text(
                            text = hl(buildInline(b.text, codeBg, accent)),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                            color = color,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    is MdBlock.Quote -> Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = hl(buildInline(b.text, codeBg, accent)),
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                    is MdBlock.Code -> Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = b.lang.ifBlank { "code" },
                                    fontFamily = plex,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                if (onCopyCode != null) {
                                    IconButton(onClick = { onCopyCode(b.code) }) {
                                        Icon(
                                            Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy code",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = b.code,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = color,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(14.dp),
                            )
                        }
                    }
                    is MdBlock.Table -> Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val colCount = maxOf(b.header.size, b.rows.maxOfOrNull { it.size } ?: 1)
                        val fits = colCount <= 5
                        val colWidth = when (colCount) { 1 -> 240.dp; 2 -> 150.dp; 3 -> 108.dp; 4 -> 86.dp; else -> 74.dp }
                        val cellMod = if (fits) Modifier.weight(1f).padding(2.dp) else Modifier.width(colWidth).padding(3.dp)
                        val cellFont = if (fits && colCount >= 5) 10.5.sp else 12.sp
                        Column(modifier = (if (fits) Modifier else Modifier.horizontalScroll(rememberScrollState())).padding(8.dp)) {
                            Row {
                                b.header.forEach { h ->
                                    Text(
                                        text = h,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = cellFont,
                                        color = color,
                                        maxLines = 2,
                                        modifier = cellMod,
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            b.rows.forEach { row ->
                                Row {
                                    row.forEachIndexed { idx, cell ->
                                        Text(
                                            text = buildInline(cell, codeBg, accent),
                                            fontWeight = if (idx == 0) FontWeight.Medium else FontWeight.Normal,
                                            fontSize = cellFont,
                                            lineHeight = (cellFont.value * 1.3f).sp,
                                            color = if (idx == 0) color else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = cellMod,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (showCursor && blocks.isEmpty()) {
                Text("▍", color = accent, fontSize = 16.sp)
            }
        }
    }
}
