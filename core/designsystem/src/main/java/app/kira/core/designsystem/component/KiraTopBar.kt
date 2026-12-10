package app.kira.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraSparkle
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Slim editorial top bar: navigation affordance on the left (menu or back), the KIRA
 * wordmark, and an optional section micro-text on the right.
 */
@Composable
fun KiraTopBar(
    navigationGlyph: KiraGlyph,
    navigationLabel: String,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingMicrotext: String? = null,
) {
    Row(
        modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KiraIconButton(navigationGlyph, navigationLabel, onNavigationClick)
        Spacer(Modifier.width(4.dp))
        KiraText("KIRA", style = KiraTheme.typography.subtitle.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold))
        Spacer(Modifier.width(6.dp))
        KiraSparkle(KiraTheme.colors.accent, Modifier.size(8.dp))
        Spacer(Modifier.weight(1f))
        if (trailingMicrotext != null) {
            KiraMicrotext(trailingMicrotext, Modifier.padding(end = 12.dp))
        }
    }
}
