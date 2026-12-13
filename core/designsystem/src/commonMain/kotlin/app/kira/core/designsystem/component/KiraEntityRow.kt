package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.theme.KiraTheme

/**
 * A stored item in a list (a semester, a subject, a project): the user's colour as a dot, the
 * title, an optional caption and an optional tag on the right (for example "Archivado").
 * The whole row is one 56 dp target that opens the item.
 */
@Composable
fun KiraEntityRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null,
    caption: String? = null,
    tag: String? = null,
) {
    val colors = KiraTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(KiraTheme.shapes.tag)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(color ?: colors.outline))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            KiraText(title, style = KiraTheme.typography.subtitle, color = colors.onBackground)
            if (caption != null) {
                KiraText(caption, style = KiraTheme.typography.bodySmall, color = colors.onBackgroundMuted)
            }
        }
        if (tag != null) {
            KiraTag(tag, Modifier.padding(start = 8.dp))
        }
        KiraGlyphIcon(KiraGlyph.Arrow, colors.onBackgroundMuted, size = 18.dp)
    }
}

/**
 * A date that opens the calendar when tapped. Shows [valueText] or [placeholder], and a small
 * "clear" button when a date is set and [onClear] is given.
 */
@Composable
fun KiraDateField(
    label: String,
    valueText: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    clearLabel: String? = null,
    onClear: (() -> Unit)? = null,
    error: String? = null,
) {
    val colors = KiraTheme.colors
    val shape = KiraTheme.shapes.tag
    Column(modifier.fillMaxWidth()) {
        KiraText(label.uppercase(), style = KiraTheme.typography.micro, color = colors.onBackgroundMuted)
        Spacer(Modifier.size(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(shape)
                    .background(colors.surface, shape)
                    .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                KiraText(
                    valueText ?: placeholder,
                    style = KiraTheme.typography.body,
                    color = if (valueText != null) colors.onBackground else colors.onBackgroundMuted,
                )
            }
            if (valueText != null && onClear != null && clearLabel != null) {
                Spacer(Modifier.width(8.dp))
                KiraIconButton(KiraGlyph.Close, contentDescription = clearLabel, onClick = onClear)
            }
        }
        if (error != null) {
            Spacer(Modifier.size(6.dp))
            KiraText(error, style = KiraTheme.typography.bodySmall, color = colors.error)
        }
    }
}
