package app.prism.ui.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.semantics.Role
import dev.supergooey.materialglass.components.PressShape
import dev.supergooey.materialglass.components.PressSpring
import dev.supergooey.materialglass.glass.GlassAppearance
import dev.supergooey.materialglass.glass.GlassCorners
import dev.supergooey.materialglass.glass.GlassGroup
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.sizedFor
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.lerp

/**
 * A MaterialGlass pressable pill following appearance.md and motion.md:
 * 75% alpha container tint, bevel/extrusion sized to height, morph to PressShape.corner
 * and 1.12x scale on press (read only in draw/measure, no ripple), crisp 0 merge at rest.
 */
@Composable
fun GlassScope.GlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    tintAlpha: Float = 0.75f,
    group: GlassGroup? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press = remember { Animatable(0f) }
    PressSpring(interactionSource, press, MaterialTheme.motionScheme.slowSpatialSpec())
    val squish by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "glassPillSquish",
    )
    val appearance = remember(height) { GlassAppearance().sizedFor(height) }

    Box(
        modifier = modifier
            .heightIn(min = height)
            .glass(
                corners = GlassCorners(lerp(height / 2, PressShape.corner(height), squish)),
                tint = containerColor.copy(alpha = containerColor.alpha * tintAlpha),
                group = group,
                appearance = appearance,
                scale = PressShape.scale(if (enabled) press.value else 0f),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor,
            content = { androidx.compose.foundation.layout.Row(content = content) },
        )
    }
}
