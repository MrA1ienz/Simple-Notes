// Small shared UI pieces: icon buttons, pills, buttons, hairline dividers, panels.
package dev.local.simplenotes.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TopIconButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    val colors = LocalAppColors.current
    val tint = if (active) colors.onButton else colors.text
    if (LocalStyle.current.bracketed) {
        // Terminal style: gear is [*], back is <-, other icons become bracketed text.
        val glyph = when (label) {
            "Settings" -> "[*]"
            "Back" -> "<-"
            else -> buttonLabel(label)
        }
        Box(
            modifier = modifier
                .pressable(role = Role.Button, onClickLabel = label, onClick = onClick)
                .size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, style = MaterialTheme.typography.labelLarge, color = if (active) colors.text else colors.secondary)
        }
        return
    }
    Box(
        modifier = modifier
            .pressable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .size(48.dp)
            .clip(CircleShape)
            .then(if (active) Modifier.background(colors.buttonFill) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .widthIn()
            .height(1.dp)
            .background(LocalAppColors.current.hairline)
    )
}

@Composable
fun FilledButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val st = LocalStyle.current
    if (st.bracketed) {
        // Mono: plain bracketed text action, no fill ([ save ]).
        Box(
            modifier = modifier
                .pressable(role = Role.Button, onClick = onClick)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel(text), style = MaterialTheme.typography.labelLarge, color = colors.text, fontWeight = FontWeight.Medium)
        }
        return
    }
    val corner: androidx.compose.ui.graphics.Shape =
        if (st.pillButtons) RoundedCornerShape(50) else RoundedCornerShape(st.buttonCorner)
    Box(
        modifier = modifier
            .pressable(role = Role.Button, onClick = onClick)
            .clip(corner)
            .background(colors.buttonFill)
            .defaultMinSize(minHeight = if (st.pillButtons) 56.dp else 48.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onButton,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    val colors = LocalAppColors.current
    if (!LocalStyle.current.panelFilled) {
        // Open styles: plain text action, no box, no icon (Mono: [ share ]).
        Box(
            modifier = modifier
                .pressable(role = Role.Button, onClick = onClick)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(buttonLabel(text), style = MaterialTheme.typography.labelLarge, color = colors.text)
        }
        return
    }
    Row(
        modifier = modifier
            .pressable(role = Role.Button, onClick = onClick)
            .clip(RoundedCornerShape(LocalStyle.current.buttonCorner))
            .border(BorderStroke(LocalStyle.current.borderWidth, colors.hairline), RoundedCornerShape(LocalStyle.current.buttonCorner))
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 24.dp, vertical = pick(14.dp, 12.dp)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.text,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = colors.text)
    }
}

/** Rounded segmented switch, used for Named/Quick and for the settings choices. */
@Composable
fun SegmentedPills(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    if (!LocalStyle.current.panelFilled) {
        // Open styles: plain text tabs (Minimal: Named / Quick, selected white;
        // Mono: [ named ] selected). No pill track, fill or border.
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .pressable(role = Role.Tab) { onSelect(index) }
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (selected) buttonLabel(label) else label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.text else colors.secondary,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
        return
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(BorderStroke(LocalStyle.current.borderWidth, colors.hairline), RoundedCornerShape(50))
            .background(colors.panel)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .pressable(role = Role.Tab) { onSelect(index) }
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) colors.buttonFill else Color.Transparent)
                    .padding(horizontal = if (options.size >= 4) 10.dp else pick(14.dp, 16.dp), vertical = pick(6.dp, 15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = if (options.size >= 4) {
                        MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 14.sp)
                    } else {
                        MaterialTheme.typography.labelMedium
                    },
                    color = if (selected) colors.onButton else colors.secondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val st = LocalStyle.current
    val label = when {
        st.bracketed -> "-- " + text.lowercase().replaceFirstChar { it.uppercase() } + " --"
        !st.panelFilled -> text.lowercase().replaceFirstChar { it.uppercase() }
        else -> text.uppercase()
    }
    val style = if (!st.panelFilled) {
        MaterialTheme.typography.labelMedium.copy(letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified)
    } else {
        MaterialTheme.typography.labelSmall
    }
    Text(
        text = label,
        style = style,
        color = colors.secondary,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    )
}

@Composable
fun PanelBox(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(LocalStyle.current.cardCorner))
            .background(if (raised) colors.raised else colors.panel)
            .border(BorderStroke(LocalStyle.current.borderWidth, colors.hairline), RoundedCornerShape(LocalStyle.current.cardCorner)),
    ) {
        content()
    }
}

@Suppress("unused")
@Composable
fun ThinRule(width: Int = 24) {
    val colors = LocalAppColors.current
    Box(
        Modifier
            .width(width.dp)
            .height(1.dp)
            .background(colors.hairline)
    )
}

/**
 * THE press effect for the whole app (docs/UI.md section 6): a tap target shrinks to 97% while the
 * finger is down and returns on release. No ripple anywhere. Put it FIRST in the modifier chain so
 * the clip, background and border scale together with the content. [onLongClick] (optional) makes it
 * a tap + long-press target. With "Remove animations" on, the element only dims while pressed.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pressable(
    role: Role? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !reduce) Motion.PressScale else 1f, motionSpec(), label = "pressScale")
    val dim = if (pressed && reduce) 0.7f else 1f
    graphicsLayer { scaleX = scale; scaleY = scale; alpha = dim }
        .combinedClickable(
            interactionSource = source,
            indication = null,
            role = role,
            onClickLabel = onClickLabel,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onClick = onClick,
        )
}

/**
 * Text button for dialogs. Same size and text style as Material's TextButton (48 dp touch height),
 * but with the app's press effect instead of a ripple.
 */
@Composable
fun DialogAction(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .pressable(role = Role.Button, onClick = onClick)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
    }
}
