package app.prism.ui.studio

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Prism brand mark — an incoming white-light beam hitting a prism triangle and dispersing
 * into three rays in Material You tonal accents (primary, secondary, tertiary).
 */
@Composable
fun PrismLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    beamColor: Color = MaterialTheme.colorScheme.onSurface,
    colorPrimary: Color = MaterialTheme.colorScheme.primary,
    colorSecondary: Color = MaterialTheme.colorScheme.secondary,
    colorTertiary: Color = MaterialTheme.colorScheme.tertiary,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val tri = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.78f, h * 0.76f)
            lineTo(w * 0.22f, h * 0.76f)
            close()
        }
        // Incoming beam
        drawLine(
            color = beamColor,
            start = Offset(w * 0.02f, h * 0.50f),
            end = Offset(w * 0.34f, h * 0.50f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round,
        )
        // Dispersed rays out the right face
        drawLine(color = colorTertiary, start = Offset(w * 0.60f, h * 0.46f), end = Offset(w * 0.97f, h * 0.26f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawLine(color = colorPrimary, start = Offset(w * 0.62f, h * 0.50f), end = Offset(w * 0.97f, h * 0.50f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        drawLine(color = colorSecondary, start = Offset(w * 0.60f, h * 0.54f), end = Offset(w * 0.97f, h * 0.74f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        // Prism outline
        drawPath(tri, color = beamColor, style = Stroke(width = w * 0.075f))
    }
}
