package app.prism.ui.variants.v1

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.supergooey.materialglass.ui.theme.plex

private sealed interface CBlock {
    data class Code(val lang: String, val code: String) : CBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : CBlock
    data class Heading(val level: Int, val text: String) : CBlock
    data class Quote(val text: String) : CBlock
    data class Bullet(val text: String, val number: String?) : CBlock
    data class Para(val text: String) : CBlock
}

private val bulletRegex = Regex("""^\s*[-*•]\s+.*""")
private val numberedRegex = Regex("""^\s*\d+\.\s+.*""")
private val bulletPrefixRegex = Regex("""^\s*[-*•]\s+""")
private val numberedFindRegex = Regex("""^\s*(\d+)\.\s+(.*)""")

private fun parseCompactBlocks(md: String): List<CBlock> {
    val lines = md.replace("\r\n", "\n").split("\n")
    val out = mutableListOf<CBlock>()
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
                out += CBlock.Code(lang, buf.toString())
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
                out += CBlock.Table(header, rows)
            }
            line.startsWith("#") -> {
                val level = line.takeWhile { it == '#' }.length.coerceIn(1, 4)
                out += CBlock.Heading(level, line.drop(level).trim())
                i++
            }
            line.trimStart().startsWith(">") -> {
                out += CBlock.Quote(line.trimStart().removePrefix(">").trim())
                i++
            }
            bulletRegex.matches(line) -> {
                out += CBlock.Bullet(line.replace(bulletPrefixRegex, ""), null)
                i++
            }
            numberedRegex.matches(line) -> {
                val m = numberedFindRegex.find(line)!!
                out += CBlock.Bullet(m.groupValues[2], m.groupValues[1] + ".")
                i++
            }
            line.isBlank() -> i++
            else -> {
                val buf = StringBuilder(line)
                i++
                while (
                    i < lines.size && lines[i].isNotBlank() &&
                    !lines[i].trimStart().startsWith("```") &&
                    !lines[i].startsWith("#") &&
                    !lines[i].trimStart().startsWith("|") &&
                    !lines[i].trimStart().startsWith(">") &&
                    !bulletRegex.matches(lines[i]) &&
                    !numberedRegex.matches(lines[i])
                ) {
                    buf.append(' ').append(lines[i].trim())
                    i++
                }
                out += CBlock.Para(buf.toString())
            }
        }
    }
    return out
}

private fun compactInline(text: String, codeBg: Color, accent: Color): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i) {
                    withStyle(
                        SpanStyle(
                            fontFamily = plex,
                            fontSize = 11.sp,
                            background = codeBg,
                            color = accent,
                        ),
                    ) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '*' && !text.startsWith("**", i) -> {
                val end = text.indexOf('*', i + 1)
                if (end > i + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}

/**
 * Narrow-column reading renderer for the triptych panes. Same markdown dialect as
 * [app.prism.ui.glass.MarkdownText], tuned for ~110dp wide columns: tight type,
 * inline bullets, horizontally scrolling code blocks, and tables folded into
 * label/value rows so they never crush into unreadable cells.
 */
@Composable
internal fun CompactMarkdown(
    markdown: String,
    modifier: Modifier = Modifier,
    onCopyCode: ((String) -> Unit)? = null,
    showCursor: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    val blocks = remember(markdown) { parseCompactBlocks(markdown) }
    val scheme = MaterialTheme.colorScheme
    val codeBg = scheme.primaryContainer.copy(alpha = 0.55f)
    val accent = scheme.primary
    val body = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 12.5.sp,
        lineHeight = 17.5.sp,
        letterSpacing = 0.1.sp,
    )
    val lastIndex = blocks.lastIndex
    val lastIsText = lastIndex >= 0 && (blocks[lastIndex] is CBlock.Para || blocks[lastIndex] is CBlock.Bullet)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        blocks.forEachIndexed { index, block ->
            val withCursor = showCursor && lastIsText && index == lastIndex
            when (block) {
                is CBlock.Heading -> Text(
                    text = compactInline(block.text, codeBg, accent),
                    style = body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp),
                    color = color,
                )
                is CBlock.Para -> Text(
                    text = compactInline(block.text + if (withCursor) " ▍" else "", codeBg, accent),
                    style = body,
                    color = color,
                )
                is CBlock.Bullet -> {
                    val prefix = block.number?.let { "$it " } ?: "• "
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.SemiBold)) { append(prefix) }
                            append(compactInline(block.text + if (withCursor) " ▍" else "", codeBg, accent))
                        },
                        style = body,
                        color = color,
                    )
                }
                is CBlock.Quote -> Text(
                    text = compactInline(block.text, codeBg, accent),
                    style = body.copy(fontStyle = FontStyle.Italic),
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
                is CBlock.Code -> CompactCodeBlock(block, onCopyCode, color)
                is CBlock.Table -> CompactTable(block, codeBg, accent, color)
            }
        }
        if (showCursor && !lastIsText) {
            Text("▍", color = accent, style = body)
        }
    }
}

@Composable
private fun CompactCodeBlock(
    block: CBlock.Code,
    onCopyCode: ((String) -> Unit)?,
    color: Color,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = scheme.surfaceContainerHighest,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = block.lang.ifBlank { "code" },
                    fontFamily = plex,
                    fontSize = 9.5.sp,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (onCopyCode != null) {
                    IconButton(
                        onClick = { onCopyCode(block.code) },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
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
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                color = color,
                softWrap = false,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun CompactTable(
    block: CBlock.Table,
    codeBg: Color,
    accent: Color,
    color: Color,
) {
    val scheme = MaterialTheme.colorScheme
    val cellStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 11.5.sp,
        lineHeight = 15.5.sp,
        letterSpacing = 0.1.sp,
    )
    Surface(
        color = scheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            block.rows.forEachIndexed { rowIndex, row ->
                if (rowIndex > 0) {
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = compactInline(row.firstOrNull().orEmpty(), codeBg, accent),
                        style = cellStyle.copy(fontWeight = FontWeight.SemiBold),
                        color = color,
                    )
                    block.header.drop(1).forEachIndexed { col, header ->
                        val cell = row.getOrNull(col + 1) ?: return@forEachIndexed
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                                    append(header)
                                    append(": ")
                                }
                                append(compactInline(cell, codeBg, accent))
                            },
                            style = cellStyle,
                            color = color,
                        )
                    }
                }
            }
        }
    }
}
