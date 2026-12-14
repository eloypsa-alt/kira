package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme

enum class KiraPanelTone { Graphite, Accent, Outline }

/**
 * Asymmetric content block. Replaces the generic Material card: no elevation, no shadow,
 * opposite-corner radii, and three tones (dark surface, olive, hairline outline).
 */
@Composable
fun KiraPanel(
    modifier: Modifier = Modifier,
    tone: KiraPanelTone = KiraPanelTone.Graphite,
    mirrored: Boolean = false,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = KiraTheme.colors
    val shape = if (mirrored) KiraTheme.shapes.panelMirrored else KiraTheme.shapes.panel
    var m = modifier.clip(shape)
    m = when (tone) {
        // Same soft top light as the organic cards, so panels and cards read as one family (2D).
        KiraPanelTone.Graphite -> m.background(
            Brush.verticalGradient(listOf(lerp(colors.surface, Color.White, 0.05f), colors.surface)),
        )
        KiraPanelTone.Accent -> m.background(colors.accentContainer)
        KiraPanelTone.Outline -> m.border(1.dp, colors.outline, shape)
    }
    if (onClick != null) m = m.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
    Box(m.padding(KiraTheme.spacing.l), content = content)
}
