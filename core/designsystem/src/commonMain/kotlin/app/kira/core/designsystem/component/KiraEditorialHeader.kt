package app.kira.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Editorial cover of a screen (Phase 2D): the largest text on the page, an optional line under
 * it and a decorative piece of art (usually a [app.kira.core.designsystem.illustration.KiraSculpture])
 * behind the end side. The art is hidden from accessibility; the headline is a heading.
 */
@Composable
fun KiraEditorialHeader(
    headline: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    art: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxWidth()) {
        if (art != null) {
            Box(Modifier.align(Alignment.CenterEnd).clearAndSetSemantics {}) { art() }
        }
        Column(Modifier.fillMaxWidth(0.72f).padding(vertical = 8.dp)) {
            KiraText(headline, Modifier.semantics { heading() }, style = KiraTheme.typography.display)
            if (subtitle != null) {
                Spacer(Modifier.height(12.dp))
                KiraText(subtitle, style = KiraTheme.typography.body, color = KiraTheme.colors.onBackgroundMuted)
            }
        }
    }
}
