// Style.kt - the style registry: named looks and the tokens each one controls.
// Add a style to the enum in SettingsRepository and one entry here; screens read
// tokens, never a style name. "Classic" is today's look and the default (was "Old").
package dev.local.simplenotes.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.simplenotes.data.settings.Style

/**
 * The values one style controls. Everything a look may change lives here so a
 * new style never needs edits scattered across screens.
 */
data class StyleTokens(
    val font: FontFamily,
    // Note text style (body 16sp, 1.5 line height in Classic)
    val noteText: TextStyle,
    // Spacing scale (4/8/12/16/24/32 dp)
    val spaceXs: Dp, val spaceSm: Dp, val spaceMd: Dp,
    val spaceLg: Dp, val spaceXl: Dp, val spaceXxl: Dp,
    // Corners: cards (note cards, cards), buttons, pop-ups
    val cardCorner: Dp, val buttonCorner: Dp, val popupCorner: Dp,
    // Hairline border weight
    val borderWidth: Dp,
    // true = panels filled with the panel colour; false = open, hairline-only
    val panelFilled: Boolean,
    // How the saved-notes list presents: CARDS = bordered note cards, TEXT = plain lines
    val listMode: ListMode,
    // Buttons: filled pill vs plain text
    val buttonStyle: ButtonStyle,
    // How panels separate: BORDER = hairline border, LINE = divider line only, NONE
    val dividerStyle: DividerStyle,
    // Motion
    val motionEnabled: Boolean,
    val durationMs: Int,
    val easing: CubicBezierEasing,
    // true = the refined variant of the current look (Polished): same colours, tidy details
    val refined: Boolean,
    // Divider line colour on AMOLED (null = theme hairline): Minimal #1F1F1F, Mono #333333
    val lineColor: androidx.compose.ui.graphics.Color? = null,
    // Mono text buttons: [ save ], [*] gear, <- back
    val bracketed: Boolean = false,
    // The single primary action is a full pill (Minimal Save)
    val pillButtons: Boolean = false,
    // Supreme: Light body text against Medium, larger headings
    val weightContrast: Boolean = false,
)

enum class ListMode { CARDS, TEXT }
enum class ButtonStyle { FILLED, PLAIN }
enum class DividerStyle { BORDER, LINE, NONE }

/** Style -> tokens. One entry per enum value; screens read tokens, never a style name. */
object Styles {
    private fun tokens(
        font: FontFamily,
        noteWeight: FontWeight, noteSize: Int,
        card: Dp, button: Dp, popup: Dp,
        border: Dp, filled: Boolean, listMode: ListMode,
        buttonStyle: ButtonStyle, divider: DividerStyle,
        motion: Boolean, refined: Boolean = false,
        lineColor: androidx.compose.ui.graphics.Color? = null,
        bracketed: Boolean = false, pillButtons: Boolean = false,
        weightContrast: Boolean = false,
    ) = StyleTokens(
        font = font,
        noteText = TextStyle(fontFamily = font, fontWeight = noteWeight, fontSize = noteSize.sp, lineHeight = (noteSize * 1.5f).sp),
        spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
        cardCorner = card, buttonCorner = button, popupCorner = popup,
        borderWidth = border,
        panelFilled = filled,
        listMode = listMode,
        buttonStyle = buttonStyle,
        dividerStyle = divider,
        motionEnabled = motion,
        refined = refined,
        lineColor = lineColor, bracketed = bracketed, pillButtons = pillButtons,
        weightContrast = weightContrast,
        durationMs = if (motion) 200 else 0,
        easing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
    )

    private val tokens = mapOf(
        // Classic = exactly today's look (docs/UI.md), pixel for pixel.
        Style.Classic to tokens(
            font = Inter,
            noteWeight = FontWeight.Normal, noteSize = 16,
            card = 16.dp, button = 14.dp, popup = 24.dp,
            border = 1.dp, filled = true,
            listMode = ListMode.CARDS,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.BORDER,
            motion = true,
        ),
        // Polished = the Classic look done carefully: same colours, font and layout.
        // One 16dp radius for cards and buttons, 48dp targets for pills.
        Style.Polished to tokens(
            font = Inter,
            noteWeight = FontWeight.Normal, noteSize = 16,
            card = 16.dp, button = 16.dp, popup = 24.dp,
            border = 1.dp, filled = true,
            listMode = ListMode.CARDS,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.BORDER,
            motion = true, refined = true,
        ),
        // Minimal = typographic only (reference design/minimal): 17sp body, no fills/borders,
        // 12% white dividers, plain text list, one pill primary (Save).
        Style.Minimal to tokens(
            font = Inter,
            noteWeight = FontWeight.Normal, noteSize = 17,
            card = 0.dp, button = 0.dp, popup = 0.dp,
            border = 0.dp, filled = false,
            listMode = ListMode.TEXT,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.LINE,
            motion = true, refined = true,
            lineColor = androidx.compose.ui.graphics.Color(0xFF1F1F1F), pillButtons = true,
        ),
        // Mono = terminal (reference design/mono): monospace (platform stand-in, JetBrains Mono
        // not bundled), square, 20% white 1dp lines, bracketed labels, plain text actions.
        Style.Mono to tokens(
            font = FontFamily.Monospace,
            noteWeight = FontWeight.Normal, noteSize = 16,
            card = 0.dp, button = 0.dp, popup = 0.dp,
            border = 1.dp, filled = false,
            listMode = ListMode.TEXT,
            buttonStyle = ButtonStyle.PLAIN, divider = DividerStyle.LINE,
            motion = true, refined = true,
            lineColor = androidx.compose.ui.graphics.Color(0xFF333333), bracketed = true,
        ),
        // Supreme = weight contrast: Light 300 body (18sp) against Medium 500 larger headings,
        // open layout, square filled Save, one hairline grey rule. See docs/UI.md "Style: Supreme".
        Style.Supreme to tokens(
            font = Inter,
            noteWeight = FontWeight.Light, noteSize = 18,
            card = 0.dp, button = 0.dp, popup = 0.dp,
            border = 0.dp, filled = false,
            listMode = ListMode.TEXT,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.LINE,
            motion = true, refined = true,
            lineColor = androidx.compose.ui.graphics.Color(0xFF2E2E2E), weightContrast = true,
        ),
    )

    fun of(style: Style): StyleTokens = tokens.getValue(style)
}

/**
 * Value switch for small look differences: [classic] is returned in Classic (so that style
 * stays pixel-identical), [other] in every other style. Pass the exact old literal as [classic].
 */
@Composable
fun <T> pick(classic: T, other: T): T = if (!LocalStyle.current.refined) classic else other

/** Mono text-button label: [ save ]. Plain label in every other style. */
@Composable
fun buttonLabel(text: String): String =
    if (LocalStyle.current.bracketed) "[ " + text.lowercase() + " ]" else text
