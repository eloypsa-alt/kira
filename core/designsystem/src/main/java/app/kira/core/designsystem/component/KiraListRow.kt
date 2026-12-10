package app.kira.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Navigational row: glyph, title, optional caption and a trailing arrow.
 * Used in the drawer and in the quick-access lists.
 */
@Composable
fun KiraListRow(
    title: String,
    glyph: KiraGlyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    selected: Boolean = false,
) {
    val colors = KiraTheme.colors
    val fg = if (selected) colors.accent else colors.onBackground
    Row(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(KiraTheme.shapes.tag)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KiraGlyphIcon(glyph, fg)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            KiraText(title, style = KiraTheme.typography.subtitle, color = fg)
            if (caption != null) {
                KiraText(caption, style = KiraTheme.typography.bodySmall, color = colors.onBackgroundMuted)
            }
        }
        KiraGlyphIcon(KiraGlyph.Arrow, colors.onBackgroundMuted, size = 18.dp)
    }
}
