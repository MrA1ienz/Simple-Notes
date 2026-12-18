// Colour palettes for the three themes. Pure monochrome, from docs/UI.md.
package dev.local.simplenotes.ui.theme

import androidx.compose.ui.graphics.Color

data class AppColors(
    val background: Color,
    val panel: Color,
    val raised: Color,
    val hairline: Color,
    val text: Color,
    val secondary: Color,
    val faint: Color,
    val buttonFill: Color,
    val onButton: Color,
)

val AmoledColors = AppColors(
    background = Color(0xFF000000),
    panel = Color(0xFF121212),
    raised = Color(0xFF1C1C1C),
    hairline = Color(0xFF262626),
    text = Color(0xFFF5F5F5),
    secondary = Color(0xFF9E9E9E),
    faint = Color(0xFF5C5C5C),
    buttonFill = Color(0xFFF5F5F5),
    onButton = Color(0xFF000000),
)

val DarkColors = AppColors(
    background = Color(0xFF121212),
    panel = Color(0xFF1E1E1E),
    raised = Color(0xFF2A2A2A),
    hairline = Color(0xFF333333),
    text = Color(0xFFEDEDED),
    secondary = Color(0xFFA0A0A0),
    faint = Color(0xFF5C5C5C),
    buttonFill = Color(0xFFEDEDED),
    onButton = Color(0xFF121212),
)

val LightColors = AppColors(
    background = Color(0xFFFFFFFF),
    panel = Color(0xFFF2F2F2),
    raised = Color(0xFFE6E6E6),
    hairline = Color(0xFFDADADA),
    text = Color(0xFF111111),
    secondary = Color(0xFF666666),
    faint = Color(0xFFB0B0B0),
    buttonFill = Color(0xFF111111),
    onButton = Color(0xFFFFFFFF),
)
