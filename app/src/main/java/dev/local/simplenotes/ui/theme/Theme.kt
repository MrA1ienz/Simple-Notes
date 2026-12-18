// Compose theme: Inter font, monochrome colours, smallest M3 surface mapping.
package dev.local.simplenotes.ui.theme

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.simplenotes.R
import dev.local.simplenotes.data.settings.Style
import dev.local.simplenotes.data.settings.ThemeMode

val Inter = FontFamily(
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
)

/** Type scale in [font] (Inter in Classic/Polished/Minimal, platform monospace in Mono). */
fun typographyFor(font: FontFamily, weightContrast: Boolean = false) = if (weightContrast) supremeTypography(font) else classicTypography(font)

/** Supreme: Light (300) body against Medium (500) headings and labels, headings larger. */
private fun supremeTypography(font: FontFamily): Typography {
    val base = classicTypography(font)
    fun TextStyle.light() = copy(fontWeight = FontWeight.Light)
    return base.copy(
        headlineMedium = base.headlineMedium.copy(fontSize = 28.sp, lineHeight = 34.sp),
        titleLarge = base.titleLarge.copy(fontSize = 24.sp, lineHeight = 30.sp),
        titleMedium = base.titleMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
        bodyLarge = base.bodyLarge.light(),
        bodyMedium = base.bodyMedium.light(),
    )
}

private fun classicTypography(font: FontFamily) = Typography(
    headlineMedium = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 22.sp, lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 20.sp, lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 18.sp, lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = font, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp,
    ),
)

val LocalAppColors = staticCompositionLocalOf { AmoledColors }

/** The current style's tokens (registry in Style.kt). */
val LocalStyle = staticCompositionLocalOf { Styles.of(Style.Classic) }

/**
 * Motion tokens (docs/UI.md section 6): ONE duration, ONE easing, ONE press scale for the whole app.
 * Every animation takes its numbers from here; nothing else hard-codes a duration.
 */
object Motion {
    const val DurationMs = 200
    val Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    const val PressScale = 0.97f
    /** Dialogs rise this far while fading in (and sink this far while fading out). */
    val Rise = 8.dp
    /** Screen slides travel only a short distance (1/N of the screen) while fading. */
    const val SlideFraction = 8
}

/** True when Android's "Remove animations" (animator scale 0) is on: then nothing moves. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** The shared tween, or an instant jump when animations are removed. */
@Composable
fun <T> motionSpec(): FiniteAnimationSpec<T> {
    if (LocalReduceMotion.current) return snap()
    val st = LocalStyle.current
    return tween(st.durationMs, easing = st.easing)
}

@Composable
private fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    fun read() = Settings.Global.getFloat(
        context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
    ) == 0f
    var reduce by remember { mutableStateOf(read()) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { reduce = read() }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer,
        )
        reduce = read()
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return reduce
}

@Composable
fun SimpleNotesTheme(themeMode: ThemeMode, style: Style = Style.Classic, content: @Composable () -> Unit) {
    val tokens = Styles.of(style)
    var colors = when (themeMode) {
        ThemeMode.Amoled -> AmoledColors
        ThemeMode.Dark -> DarkColors
        ThemeMode.Light -> LightColors
    }
    // Open styles (Minimal, Mono): panels are the background (no fills); the style's
    // divider colour replaces the hairline on AMOLED (Dark/Light keep their theme hairline).
    if (!tokens.panelFilled) {
        colors = colors.copy(panel = colors.background, raised = colors.background)
        if (themeMode == ThemeMode.Amoled && tokens.lineColor != null) {
            colors = colors.copy(hairline = tokens.lineColor)
        }
    }
    val scheme = if (themeMode == ThemeMode.Light) {
        lightColorScheme(
            primary = colors.buttonFill,
            onPrimary = colors.onButton,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.background,
            onSurface = colors.text,
            surfaceVariant = colors.panel,
            onSurfaceVariant = colors.secondary,
            outline = colors.hairline,
        )
    } else {
        darkColorScheme(
            primary = colors.buttonFill,
            onPrimary = colors.onButton,
            background = colors.background,
            onBackground = colors.text,
            surface = colors.background,
            onSurface = colors.text,
            surfaceVariant = colors.panel,
            onSurfaceVariant = colors.secondary,
            outline = colors.hairline,
        )
    }
    val reduceMotion = rememberReduceMotion()
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalReduceMotion provides reduceMotion,
        LocalStyle provides tokens,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typographyFor(tokens.font, tokens.weightContrast),
            content = content,
        )
    }
}
