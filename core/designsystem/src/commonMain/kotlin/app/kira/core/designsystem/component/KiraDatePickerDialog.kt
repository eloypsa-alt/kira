package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.kira.core.designsystem.illustration.KiraSketchCalendarPage
import app.kira.core.designsystem.illustration.KiraSketchPencil
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Date selection with the Material 3 calendar dressed in KIRA colours (decision E2 of Phase 2B):
 * a proven, accessible calendar instead of a hand-drawn one. Dates travel as UTC midnight
 * milliseconds, the Material 3 convention; callers convert to and from `LocalDate`.
 *
 * The panel is KIRA's own (not Material's `DatePickerDialog`) so that, like every KIRA dialog,
 * it carries its own pair of cartoon sketches outside the panel: a calendar page with a circled
 * day and a pencil. The content scrolls when the screen is short.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KiraDatePickerDialog(
    initialSelectedDateMillis: Long?,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialSelectedDateMillis)
    val colors = KiraTheme.colors
    val shape = KiraTheme.shapes.panel
    val pickerColors = DatePickerDefaults.colors(
        containerColor = colors.surface,
        titleContentColor = colors.onBackgroundMuted,
        headlineContentColor = colors.onBackground,
        weekdayContentColor = colors.onBackgroundMuted,
        subheadContentColor = colors.onBackgroundMuted,
        navigationContentColor = colors.onBackground,
        yearContentColor = colors.onBackground,
        currentYearContentColor = colors.accent,
        selectedYearContentColor = colors.onAccent,
        selectedYearContainerColor = colors.accent,
        dayContentColor = colors.onBackground,
        selectedDayContentColor = colors.onAccent,
        selectedDayContainerColor = colors.accent,
        todayContentColor = colors.accent,
        todayDateBorderColor = colors.accent,
        dividerColor = colors.outline,
    )
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Room around the panel so the sketches can stick out of it.
        Box(Modifier.padding(horizontal = 12.dp, vertical = 48.dp).widthIn(max = 360.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.surface, shape)
                    .border(1.dp, colors.outline, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp),
            ) {
                // The year menu arrow takes the ambient content colour, not one of the picker colours.
                CompositionLocalProvider(LocalContentColor provides colors.onBackground) {
                    DatePicker(state = state, colors = pickerColors, showModeToggle = false)
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                ) {
                    KiraButton(dismissLabel, onClick = onDismiss, style = KiraButtonStyle.Outline)
                    KiraButton(confirmLabel, onClick = { onConfirm(state.selectedDateMillis) })
                }
            }
            KiraSketchCalendarPage(
                KiraSwatch.Sage.color,
                Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-44).dp).size(54.dp).rotate(9f),
            )
            KiraSketchPencil(
                KiraSwatch.Coral.color,
                Modifier.align(Alignment.BottomStart).offset(x = (-4).dp, y = 40.dp).size(46.dp).rotate(-8f),
            )
        }
    }
}
