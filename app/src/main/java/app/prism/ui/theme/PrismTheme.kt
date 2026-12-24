package app.prism.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.PaletteStyle
import dev.supergooey.materialglass.ui.theme.Typography

val PrismSeeds: List<Color> = listOf(
    Color(0xFF3F6FD8), // cobalt
    Color(0xFF4CAF50), // green (MaterialGlass default)
    Color(0xFF009688), // teal
    Color(0xFFFF7043), // coral
    Color(0xFF7E57C2), // purple
    Color(0xFFE91E63), // pink
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PrismTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    seedIndex: Int = 1,
    useWallpaper: Boolean = false,
    paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as? Activity)?.window
    if (window != null) {
        val controller = remember(window, view) { WindowCompat.getInsetsController(window, view) }
        SideEffect {
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    if (useWallpaper) {
        MaterialExpressiveTheme(
            colorScheme = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context),
            motionScheme = MotionScheme.expressive(),
            typography = Typography,
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
        }
    } else {
        val seed = PrismSeeds[seedIndex.mod(PrismSeeds.size)]
        DynamicMaterialExpressiveTheme(
            seedColor = seed,
            isDark = darkTheme,
            style = paletteStyle,
            motionScheme = MotionScheme.expressive(),
            typography = Typography,
            animate = true,
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
        }
    }
}

/**
 * Subtle, low-saturation provider accent role derived from the active theme rather than
 * three loud brand colors fighting each other on screen. Use for tiny identity dots or marks.
 */
val ColorScheme.chatgptTint: Color get() = Color(0xFF10A37F)
val ColorScheme.claudeTint: Color get() = Color(0xFFD97757)
val ColorScheme.geminiTint: Color get() = Color(0xFF4285F4)
