package app.kira.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.theme.KiraTheme

@Immutable
data class KiraTabItem(val label: String, val glyph: KiraGlyph)

/**
 * Custom primary navigation bar (not Material NavigationBar). Black ground, hairline on top,
 * the selected tab turns yellow and gets a hand-drawn scribble under its label.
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
    Column(modifier.fillMaxWidth().background(colors.background)) {
        KiraHairline(Modifier.fillMaxWidth())
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp)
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
    val fg = if (selected) colors.accent else colors.onBackgroundMuted
    Column(
        modifier
            .clip(KiraTheme.shapes.tag)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KiraGlyphIcon(item.glyph, fg)
        Spacer(Modifier.height(4.dp))
        KiraText(item.label, style = KiraTheme.typography.label, color = fg, maxLines = 1)
        Box(Modifier.height(6.dp).width(28.dp).alpha(emphasis)) {
            KiraScribble(colors.accent, Modifier.fillMaxWidth().height(6.dp), strokeWidth = 2.dp)
        }
    }
}
