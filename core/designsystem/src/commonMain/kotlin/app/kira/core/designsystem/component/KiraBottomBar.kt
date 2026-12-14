package app.kira.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.theme.KiraTheme

@Immutable
data class KiraTabItem(val label: String, val glyph: KiraGlyph)

/**
 * Custom primary navigation bar (not Material NavigationBar), organic version of Phase 2D: a
 * rounded dark capsule floating over the backdrop. The selected tab sits in a deep olive circle
 * with a soft glow of light behind it (author's request, 14 Dec 2026); the others stay muted.
 * Exposed to accessibility as a group of selectable tabs.
 */
@Composable
fun KiraBottomBar(
    items: List<KiraTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiraTheme.colors
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface.copy(alpha = 0.94f))
                .border(1.dp, colors.outline, shape)
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .selectableGroup(),
        ) {
            items.forEachIndexed { index, item ->
                KiraTab(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun KiraTab(
    item: KiraTabItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiraTheme.colors
    val motion = KiraTheme.motion
    val emphasis by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = motion.quick(),
        label = "tabEmphasis",
    )
    val glow = colors.accent
    Column(
        modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .drawBehind {
                    if (emphasis > 0f) {
                        drawCircle(
                            Brush.radialGradient(
                                0f to glow.copy(alpha = 0.7f * emphasis),
                                0.55f to glow.copy(alpha = 0.25f * emphasis),
                                1f to Color.Transparent,
                                radius = size.minDimension * 0.8f,
                            ),
                            radius = size.minDimension * 0.8f,
                        )
                        drawCircle(colors.accentContainer.copy(alpha = emphasis))
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            KiraGlyphIcon(item.glyph, lerp(colors.onBackgroundMuted, colors.onAccentContainer, emphasis))
        }
        Spacer(Modifier.height(4.dp))
        KiraText(
            item.label,
            style = KiraTheme.typography.label,
            color = if (selected) colors.onBackground else colors.onBackgroundMuted,
            maxLines = 1,
        )
    }
}
