package app.prism.ui.glass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.prism.core.model.ProviderId
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp geometric brand marks (not emojis, not stock AI icons):
 * - ChatGPT: sixfold rosette knot
 * - Claude: twelve-ray radiating starburst
 * - Gemini: four-point sparkle
 */
@Composable
fun ProviderMark(
    provider: ProviderId,
    modifier: Modifier = Modifier,
    color: Color = provider.brandColor,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val c = center
        val r = this.size.minDimension / 2f
        when (provider) {
            ProviderId.CHATGPT -> {
                // Crisp six-petal rosette with open center (readable at 15–20dp without filling into a dot).
                val stroke = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
                for (i in 0 until 6) {
                    val a = Math.toRadians((i * 60.0) - 90.0)
                    val ox = (c.x + (r * 0.46f) * cos(a)).toFloat()
                    val oy = (c.y + (r * 0.46f) * sin(a)).toFloat()
                    drawCircle(
                        color = color,
                        radius = r * 0.36f,
                        center = Offset(ox, oy),
                        style = stroke,
                    )
                }
            }
            ProviderId.CLAUDE -> {
                val stroke = Stroke(width = r * 0.19f, cap = StrokeCap.Round)
                for (i in 0 until 12) {
                    val a = i * 30f
                    rotate(degrees = a, pivot = c) {
                        drawLine(
                            color = color,
                            start = Offset(c.x, c.y - r * 0.24f),
                            end = Offset(c.x, c.y - r * 0.88f),
                            strokeWidth = r * 0.19f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            ProviderId.GEMINI -> {
                val path = Path()
                val outer = r * 0.92f
                val inner = r * 0.24f
                for (i in 0 until 8) {
                    val rad = if (i % 2 == 0) outer else inner
                    val a = Math.toRadians((i * 45.0) - 90.0)
                    val px = (c.x + rad * cos(a)).toFloat()
                    val py = (c.y + rad * sin(a)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = color)
            }
            ProviderId.DEEPSEEK -> {
                // Stylized whale: rounded body plus forked tail, readable at 15–22dp.
                val body = Path().apply {
                    moveTo(c.x - r * 0.92f, c.y + r * 0.06f)
                    cubicTo(c.x - r * 0.86f, c.y - r * 0.58f, c.x - r * 0.12f, c.y - r * 0.78f, c.x + r * 0.42f, c.y - r * 0.30f)
                    cubicTo(c.x + r * 0.64f, c.y - r * 0.10f, c.x + r * 0.60f, c.y + r * 0.46f, c.x + r * 0.18f, c.y + r * 0.66f)
                    cubicTo(c.x - r * 0.30f, c.y + r * 0.86f, c.x - r * 0.80f, c.y + r * 0.62f, c.x - r * 0.92f, c.y + r * 0.06f)
                    close()
                }
                drawPath(body, color = color)
                val tail = Path().apply {
                    moveTo(c.x + r * 0.40f, c.y + r * 0.02f)
                    lineTo(c.x + r * 0.96f, c.y - r * 0.48f)
                    lineTo(c.x + r * 0.80f, c.y + r * 0.04f)
                    lineTo(c.x + r * 0.96f, c.y + r * 0.52f)
                    close()
                }
                drawPath(tail, color = color)
            }
        }
    }
}
