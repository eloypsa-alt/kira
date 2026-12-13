package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Confirmation before an action that cannot be undone from the screen, such as deleting.
 * The safe choice ([dismissLabel]) is always present; tapping outside or Back also dismisses.
 */
@Composable
fun KiraConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        val colors = KiraTheme.colors
        val shape = KiraTheme.shapes.panel
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surface, shape)
                .border(1.dp, colors.outline, shape)
                .padding(24.dp)
                .semantics { paneTitle = title },
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KiraText(title, style = KiraTheme.typography.title, color = colors.onBackground)
            KiraText(message, style = KiraTheme.typography.body, color = colors.onBackgroundMuted)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End),
            ) {
                KiraButton(dismissLabel, onClick = onDismiss, style = KiraButtonStyle.Outline)
                KiraButton(confirmLabel, onClick = onConfirm)
            }
        }
    }
}
