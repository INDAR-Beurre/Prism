package app.prism.ui.final

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp

/**
 * Apple-HIG-inspired motion vocabulary for Prism Air:
 * - Fluid, interruptible spring curves (no linear/ease for interactive elements)
 * - Spatial consistency: elements enter from where they belong
 * - Hierarchy: short, gentle fades for content; bouncier springs for playful controls
 * - Respects system Reduce Motion (animator duration scale = 0)
 */
object PrismMotion {
    /** Standard interactive spring (response ≈ 0.38s, critically damped with slight bounce). */
    fun <T> standard(): AnimationSpec<T> = spring(dampingRatio = 0.82f, stiffness = 420f)

    /** Gentle settling spring for large surfaces and layout changes. */
    fun <T> gentle(): AnimationSpec<T> = spring(dampingRatio = 0.9f, stiffness = 260f)

    /** Slightly playful spring for pills, badges and selection indicators. */
    fun <T> bouncy(): AnimationSpec<T> = spring(dampingRatio = 0.72f, stiffness = 400f)

    /** Fast content cross-fade. */
    fun <T> fade(): AnimationSpec<T> = tween(durationMillis = 200, easing = FastOutSlowInEasing)

    /** Spatial spring for shared-axis style transitions (offsets, sizes). */
    fun <T> spatial(): AnimationSpec<T> = spring(dampingRatio = 0.86f, stiffness = 360f)

    fun spatialSize(): androidx.compose.animation.core.FiniteAnimationSpec<androidx.compose.ui.unit.IntSize> = spring(dampingRatio = 0.86f, stiffness = 360f)
    fun spatialOffset(): androidx.compose.animation.core.FiniteAnimationSpec<androidx.compose.ui.unit.IntOffset> = spring(dampingRatio = 0.86f, stiffness = 360f)
    fun spatialFloat(): androidx.compose.animation.core.FiniteAnimationSpec<Float> = spring(dampingRatio = 0.86f, stiffness = 360f)
}

/** True when the system requests reduced motion (animator duration scale = 0). */
val LocalReduceMotion = compositionLocalOf { false }

/** Spring or snap, depending on Reduce Motion. */
@Composable
fun <T> motionSpec(spec: () -> AnimationSpec<T>): AnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else spec()

/**
 * Staggered entrance: fades in, lifts gently into place and settles with a spring.
 * Used for answer cards and list content so new content arrives in a calm cascade.
 */
@Composable
fun StaggeredAppear(
    index: Int = 0,
    key: Any? = Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduce = LocalReduceMotion.current
    val progress = remember(key) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(key) {
        if (!reduce) {
            kotlinx.coroutines.delay((index.coerceAtLeast(0) * 55L))
            progress.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 320f))
        }
    }
    val p = progress.value
    androidx.compose.foundation.layout.Box(
        modifier = modifier.graphicsLayer {
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 28.dp.toPx()
            val s = 0.975f + 0.025f * p
            scaleX = s
            scaleY = s
            transformOrigin = TransformOrigin(0.5f, 0.35f)
        },
    ) { content() }
}

/** Tactile press scale (0.965×) with a snappy spring — Apple-style button feedback without ripples. */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed && enabled && !reduce) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 520f),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

