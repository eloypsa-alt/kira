package app.kira.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Single choice among a few options, shown as pills (for example a project's status or the
 * animation setting). Screen readers hear a group of radio buttons. Pass a null [label] when the
 * screen already shows a heading for the group, so it is not repeated.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> KiraOptionSelector(
    label: String?,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiraTheme.colors
    val shape = KiraTheme.shapes.pill
    Column(modifier) {
        if (label != null) {
            KiraText(label.uppercase(), style = KiraTheme.typography.micro, color = colors.onBackgroundMuted)
            Spacer(Modifier.height(8.dp))
        }
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val text = optionLabel(option)
                val fill by animateColorAsState(
                    if (isSelected) colors.accentContainer else colors.accentContainer.copy(alpha = 0f),
                    KiraTheme.motion.quick(),
                )
                Box(
                    Modifier
                        .kiraSelectBounce(isSelected)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(shape)
                        .background(fill)
                        .then(
                            if (isSelected) Modifier
                            else Modifier.border(1.dp, colors.onBackground.copy(alpha = 0.4f), shape),
                        )
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(option) })
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    KiraText(
                        text,
                        style = KiraTheme.typography.subtitle,
                        color = if (isSelected) colors.onAccentContainer else colors.onBackground,
                    )
                }
            }
        }
    }
}

/**
 * Picks one of the six [KiraSwatch] colours. Each swatch is a 48 dp target with a spoken name from
 * [swatchLabel], because colour alone must never carry meaning.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KiraColorPicker(
    label: String,
    selected: KiraSwatch,
    swatchLabel: (KiraSwatch) -> String,
    onSelect: (KiraSwatch) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiraTheme.colors
    Column(modifier) {
        KiraText(label.uppercase(), style = KiraTheme.typography.micro, color = colors.onBackgroundMuted)
        Spacer(Modifier.height(8.dp))
        FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KiraSwatch.entries.forEach { swatch ->
                val isSelected = swatch == selected
                val name = swatchLabel(swatch)
                Box(
                    Modifier
                        .kiraSelectBounce(isSelected)
                        .size(48.dp)
                        .clip(CircleShape)
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(swatch) })
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(if (isSelected) 40.dp else 32.dp)
                            .then(
                                if (isSelected) Modifier.border(2.dp, colors.onBackground, CircleShape)
                                else Modifier,
                            )
                            .padding(if (isSelected) 5.dp else 0.dp)
                            .background(swatch.color, CircleShape),
                    )
                }
            }
        }
    }
}
