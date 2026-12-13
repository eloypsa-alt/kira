package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme

/** Small status label, e.g. the phase in which a section becomes available. Not clickable. */
@Composable
fun KiraTag(text: String, modifier: Modifier = Modifier) {
    KiraText(
        text.uppercase(),
        modifier
            .clip(KiraTheme.shapes.tag)
            .background(KiraTheme.colors.surface)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = KiraTheme.typography.micro,
        color = KiraTheme.colors.accent,
    )
}
