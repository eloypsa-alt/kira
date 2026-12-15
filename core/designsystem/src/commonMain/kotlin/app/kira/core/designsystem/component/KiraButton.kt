package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.theme.KiraTheme

enum class KiraButtonStyle { Primary, Outline }

/**
 * Pill button. Primary is crema on deep olive; Outline is a thin crema hairline.
 * Always requires an [onClick]: KIRA has no decorative buttons (spec rule 17.7).
 */
@Composable
fun KiraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KiraButtonStyle = KiraButtonStyle.Primary,
    trailingGlyph: KiraGlyph? = null,
    enabled: Boolean = true,
) {
    val colors = KiraTheme.colors
    val shape = KiraTheme.shapes.pill
    val fg = if (style == KiraButtonStyle.Primary) colors.onAccentContainer else colors.onBackground
    val base = modifier
        .defaultMinSize(minHeight = 48.dp)
        .clip(shape)
        .let {
            if (style == KiraButtonStyle.Primary) it.background(colors.accentContainer)
            else it.border(1.dp, colors.onBackground.copy(alpha = 0.4f), shape)
        }
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 22.dp, vertical = 12.dp)
    Row(
        modifier = base,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KiraText(text, style = KiraTheme.typography.subtitle, color = fg)
        if (trailingGlyph != null) KiraGlyphIcon(trailingGlyph, fg, size = 18.dp)
    }
}

/** Square-ish icon button with a 48 dp touch target and a mandatory spoken label. */
@Composable
fun KiraIconButton(
    glyph: KiraGlyph,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .size(48.dp)
            .clip(KiraTheme.shapes.tag)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        KiraGlyphIcon(glyph, KiraTheme.colors.onBackground)
    }
}
