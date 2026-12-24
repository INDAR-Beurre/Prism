package app.prism.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Rich, calm backdrop drawn INSIDE `GlassScope` so floating glass controls have
 * something real to refract: warm tonal color fields plus a crisp dot lattice.
 *
 * Place this as the bottom layer inside `GlassScope { ... }`, behind scrolling content,
 * so glass toolbars/composers refract both the dot field and passing text surfaces.
 */
@Composable
fun PrismBackdrop(
    modifier: Modifier = Modifier,
    dotAlpha: Float = 0.06f,
    washAlpha: Float = 0.12f,
) {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surface
    val wash1 = lerp(scheme.primary, scheme.tertiary, 0.35f)
    val wash2 = scheme.secondary
    val wash3 = scheme.tertiary
    val dotColor = scheme.onSurfaceVariant.copy(alpha = dotAlpha)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawBehind {
                val w = size.width
                val h = size.height
                // Soft broad tonal washes give glass bevels color to bend without looking like a neon gradient.
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(wash1.copy(alpha = washAlpha), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.12f),
                        radius = w * 0.95f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(wash3.copy(alpha = washAlpha * 0.85f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.62f),
                        radius = w * 0.9f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(wash2.copy(alpha = washAlpha * 0.65f), Color.Transparent),
                        center = Offset(w * 0.42f, h * 0.92f),
                        radius = w * 0.85f,
                    ),
                )
                val step = 22.dp.toPx()
                val r = 1.35.dp.toPx()
                var y = (h % step) / 2f
                while (y < h) {
                    var x = (w % step) / 2f
                    while (x < w) {
                        drawCircle(dotColor, r, Offset(x, y))
                        x += step
                    }
                    y += step
                }
            },
    )
}

/** Compact numeric formatting helper shared by status strips. */
fun formatSeconds(ms: Long): String = "%.1fs".format(ms / 1000.0)

fun formatInt(n: Int): String = when {
    n >= 1000 -> "${n / 1000}.${(n % 1000) / 100}k"
    else -> n.toString()
}
