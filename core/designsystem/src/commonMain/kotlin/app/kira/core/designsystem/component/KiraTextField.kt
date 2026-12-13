package app.kira.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Text input with a visible label above it (never a placeholder-only label) and an optional
 * validation message below. The message is also announced by screen readers through the
 * `error` semantics. [maxLength] cuts input that is longer, so a pasted text never overflows.
 */
@Composable
fun KiraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
) {
    val colors = KiraTheme.colors
    val shape = KiraTheme.shapes.tag
    val borderColor = when {
        error != null -> colors.error
        else -> colors.onBackground.copy(alpha = 0.4f)
    }
    Column(modifier.fillMaxWidth()) {
        KiraText(label.uppercase(), style = KiraTheme.typography.micro, color = colors.onBackgroundMuted)
        Spacer(Modifier.height(8.dp))
        BasicTextField(
            value = value,
            onValueChange = { new -> onValueChange(if (maxLength != null) new.take(maxLength) else new) },
            enabled = enabled,
            singleLine = singleLine,
            textStyle = KiraTheme.typography.body.copy(color = colors.onBackground),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = imeAction,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .border(1.dp, borderColor, shape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        KiraText(placeholder, style = KiraTheme.typography.body, color = colors.onBackgroundMuted)
                    }
                    inner()
                }
            },
        )
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            KiraText(error, style = KiraTheme.typography.bodySmall, color = colors.error)
        }
    }
}
