package app.prism.ui.production

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.supergooey.materialglass.ui.theme.plex

private sealed interface PBlock {
    data class Code(val lang: String, val code: String) : PBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : PBlock
    data class Heading(val text: String) : PBlock
    data class Quote(val text: String) : PBlock
    data class Bullet(val text: String, val number: String? = null) : PBlock
    data class Para(val text: String) : PBlock
}

private val pBullet = Regex("""^\s*[-*•]\s+.*""")
private val pNum = Regex("""^\s*\d+\.\s+.*""")

private fun parsePBlocks(md: String): List<PBlock> {
    val lines = md.replace("\r\n", "\n").split("\n")
    val out = mutableListOf<PBlock>()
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
                i++
                out += PBlock.Code(lang, buf.toString())
            }
            line.trimStart().startsWith("|") && i + 1 < lines.size && lines[i + 1].contains("---") -> {
                fun splitRow(r: String) = r.trim().trim('|').split("|").map { it.trim() }
                val header = splitRow(line)
                i += 2
                val rows = mutableListOf<List<String>>()
                while (i < lines.size && lines[i].trimStart().startsWith("|")) {
                    rows += splitRow(lines[i]); i++
                }
                out += PBlock.Table(header, rows)
            }
            line.startsWith("#") -> {
                val level = line.takeWhile { it == '#' }.length.coerceIn(1, 4)
                out += PBlock.Heading(line.drop(level).trim())
                i++
            }
            line.trimStart().startsWith(">") -> {
                out += PBlock.Quote(line.trimStart().removePrefix(">").trim()); i++
            }
            pBullet.matches(line) -> {
                out += PBlock.Bullet(line.replace(Regex("""^\s*[-*•]\s+"""), "")); i++
            }
            pNum.matches(line) -> {
                val m = Regex("""^\s*(\d+)\.\s+(.*)""").find(line)!!
                out += PBlock.Bullet(m.groupValues[2], m.groupValues[1] + "."); i++
            }
            line.isBlank() -> i++
            else -> {
                val buf = StringBuilder(line)
                i++
                while (i < lines.size && lines[i].isNotBlank() &&
                    !lines[i].trimStart().startsWith("```") &&
                    !lines[i].startsWith("#") &&
                    !lines[i].trimStart().startsWith("|") &&
                    !lines[i].trimStart().startsWith(">") &&
                    !pBullet.matches(lines[i]) &&
                    !pNum.matches(lines[i])
                ) {
                    buf.append(' ').append(lines[i].trim())
                    i++
                }
                out += PBlock.Para(buf.toString())
            }
        }
    }
    return out
}

/**
 * Adds invisible zero-width break opportunities after hyphens in long hyphenated tokens so
 * narrow columns break at natural compound boundaries instead of mid-word (`connection-p / er`).
 */
private fun breakHints(s: String): String =
    if (s.length < 14) s else s.replace("-", "-\u200B")

private fun inlineMd(text: String, accent: Color): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append(breakHints(text.substring(i + 2, end)))
                    }
                    i = end + 2
                } else { append(text[i]); i++ }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i) {
                    // Clean mono in primary accent — no harsh neon background box.
                    withStyle(SpanStyle(fontFamily = plex, fontSize = 11.sp, color = accent)) {
                        append(text.substring(i + 1, end).replace("-", "-\u200B").replace("/", "/\u200B"))
                    }
                    i = end + 1
                } else { append(text[i]); i++ }
            }
            text[i] == '*' && !text.startsWith("**", i) -> {
                val end = text.indexOf('*', i + 1)
                if (end > i + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(breakHints(text.substring(i + 1, end)))
                    }
                    i = end + 1
                } else { append(text[i]); i++ }
            }
            else -> { append(text[i]); i++ }
        }
    }
}

@Composable
internal fun CompactMarkdown(
    markdown: String,
    modifier: Modifier = Modifier,
    onCopyCode: ((String) -> Unit)? = null,
    showCursor: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
    highlightQuery: String = "",
    fontScale: Float = 1f,
) {
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    if (fontScale != 1f) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(baseDensity.density, baseDensity.fontScale * fontScale),
        ) {
            CompactMarkdown(markdown, modifier, onCopyCode, showCursor, color, highlightQuery, 1f)
        }
        return
    }
    val blocks = remember(markdown) { parsePBlocks(markdown) }
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.primary
    val body = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp,
        lineBreak = LineBreak.Paragraph,
    )
    val markBg = scheme.primary.copy(alpha = 0.34f)
    val markFg = scheme.onSurface
    fun hl(a: AnnotatedString): AnnotatedString =
        if (highlightQuery.isBlank()) a else app.prism.core.features.SearchHighlighter.highlight(a, highlightQuery, markBg, markFg)
    val lastIndex = blocks.lastIndex
    val lastIsText = lastIndex >= 0 && (blocks[lastIndex] is PBlock.Para || blocks[lastIndex] is PBlock.Bullet)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        blocks.forEachIndexed { index, block ->
            val cursor = if (showCursor && lastIsText && index == lastIndex) " ▍" else ""
            when (block) {
                is PBlock.Heading -> Text(
                    text = inlineMd(block.text, accent),
                    style = body.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
                    color = color,
                )
                is PBlock.Para -> Text(text = inlineMd(block.text + cursor, accent), style = body, color = color)
                is PBlock.Bullet -> Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = accent, fontWeight = FontWeight.SemiBold)) {
                            append(block.number?.let { "$it " } ?: "• ")
                        }
                        append(inlineMd(block.text + cursor, accent))
                    },
                    style = body,
                    color = color,
                )
                is PBlock.Quote -> Text(
                    text = inlineMd(block.text, accent),
                    style = body.copy(fontStyle = FontStyle.Italic),
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp),
                )
                is PBlock.Code -> {
                    Surface(
                        color = scheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 2.dp, top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = block.lang.ifBlank { "code" },
                                    fontFamily = plex,
                                    fontSize = 9.sp,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (onCopyCode != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onCopyCode(block.code) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy code",
                                            tint = scheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = block.code,
                                fontFamily = plex,
                                fontSize = 10.sp,
                                lineHeight = 14.5.sp,
                                color = color,
                                softWrap = false,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                            )
                        }
                    }
                }
                is PBlock.Table -> {
                    // Flat label/value rows — no nested card chrome inside the answer pane.
                    Column(modifier = Modifier.fillMaxWidth()) {
                        block.rows.forEachIndexed { rowIndex, row ->
                            if (rowIndex > 0) {
                                HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                            }
                            Column(modifier = Modifier.padding(vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = inlineMd(row.firstOrNull().orEmpty(), accent),
                                    style = body.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, lineHeight = 15.5.sp),
                                    color = color,
                                )
                                block.header.drop(1).forEachIndexed { col, header ->
                                    val cell = row.getOrNull(col + 1) ?: return@forEachIndexed
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = scheme.onSurfaceVariant)) { append("$header: ") }
                                            append(inlineMd(cell, accent))
                                        },
                                        style = body.copy(fontSize = 11.sp, lineHeight = 15.sp),
                                        color = color,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showCursor && !lastIsText) {
            Text("▍", color = accent, style = body)
        }
    }
}
