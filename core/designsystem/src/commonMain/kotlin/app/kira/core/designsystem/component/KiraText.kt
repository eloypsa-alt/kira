package app.kira.core.designsystem.component

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import app.kira.core.designsystem.theme.KiraTheme

/** Base text primitive. Defaults to body style in the primary foreground colour. */
@Composable
fun KiraText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = KiraTheme.typography.body,
    color: Color = KiraTheme.colors.onBackground,
    textAlign: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color, textAlign = textAlign),
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
    )
}

/** Large ExtraBold headline. Marked as a heading for screen-reader navigation. */
@Composable
fun KiraHeadline(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = KiraTheme.typography.headline,
    color: Color = KiraTheme.colors.onBackground,
) {
    KiraText(text, modifier.semantics { heading() }, style = style, color = color)
}

/** Small yellow upper-case micro-text, the editorial "kicker" above headlines. */
@Composable
fun KiraMicrotext(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = KiraTheme.colors.accent,
) {
    KiraText(text.uppercase(), modifier, style = KiraTheme.typography.micro, color = color)
}
