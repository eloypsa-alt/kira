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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.kira.core.designsystem.illustration.KiraSketchExclamation
import app.kira.core.designsystem.illustration.KiraSketchWarning
import app.kira.core.designsystem.theme.KiraTheme

/** Neutral asks for a plain confirmation; Danger adds cartoon warning sketches outside the panel. */
enum class KiraDialogTone { Neutral, Danger }

/**
 * Confirmation before an action that cannot be undone from the screen, such as deleting.
 * The safe choice ([dismissLabel]) is always present; tapping outside or Back also dismisses.
 * With [KiraDialogTone.Danger], two hand-drawn sketches (an exclamation and a warning sign)
 * sit just outside the panel and "boil" like a 2D cartoon while motion is on.
 */
@Composable
fun KiraConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    tone: KiraDialogTone = KiraDialogTone.Neutral,
) {
    Dialog(onDismissRequest = onDismiss) {
        val colors = KiraTheme.colors
        val shape = KiraTheme.shapes.panel
        val danger = tone == KiraDialogTone.Danger
        // Room above and below the panel so the sketches can stick out of it.
        Box(Modifier.fillMaxWidth().padding(vertical = if (danger) 60.dp else 0.dp)) {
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                ) {
                    KiraButton(dismissLabel, onClick = onDismiss, style = KiraButtonStyle.Outline)
                    KiraButton(confirmLabel, onClick = onConfirm)
                }
            }
            if (danger) {
                KiraSketchExclamation(
                    colors.accent,
                    Modifier.align(Alignment.TopStart).offset(x = 4.dp, y = (-62).dp).size(60.dp).rotate(-10f),
                )
                KiraSketchWarning(
                    colors.error,
                    Modifier.align(Alignment.BottomEnd).offset(x = (-12).dp, y = 46.dp).size(52.dp).rotate(8f),
                )
            }
        }
    }
}
