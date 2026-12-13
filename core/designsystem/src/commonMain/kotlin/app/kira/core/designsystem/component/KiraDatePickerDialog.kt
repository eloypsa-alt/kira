package app.kira.core.designsystem.component

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Date selection with the Material 3 calendar dressed in KIRA colours (decision E2 of Phase 2B):
 * a proven, accessible calendar instead of a hand-drawn one. Dates travel as UTC midnight
 * milliseconds, the Material 3 convention; callers convert to and from `LocalDate`.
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
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            KiraButton(confirmLabel, onClick = { onConfirm(state.selectedDateMillis) }, modifier = Modifier)
        },
        dismissButton = {
            KiraButton(dismissLabel, onClick = onDismiss, style = KiraButtonStyle.Outline)
        },
        shape = KiraTheme.shapes.panel,
        colors = pickerColors,
        tonalElevation = 0.dp,
    ) {
        DatePicker(state = state, colors = pickerColors, showModeToggle = false)
    }
}
