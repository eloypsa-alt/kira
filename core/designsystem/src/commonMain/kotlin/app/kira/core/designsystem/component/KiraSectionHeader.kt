package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraSparkle
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Numbered section header ("01 — Agenda"), the editorial index that structures every screen.
 */
@Composable
fun KiraSectionHeader(
    index: String,
    title: String,
    modifier: Modifier = Modifier,
    kicker: String? = null,
) {
    val colors = KiraTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KiraText(index, style = KiraTheme.typography.micro, color = colors.accentDeep)
            Spacer(Modifier.width(10.dp))
            KiraHairline(Modifier.weight(1f))
            if (kicker != null) {
                Spacer(Modifier.width(10.dp))
                KiraSparkle(colors.accent, Modifier.width(10.dp).height(10.dp))
                Spacer(Modifier.width(6.dp))
                KiraMicrotext(kicker)
            }
        }
        Spacer(Modifier.height(KiraTheme.spacing.s))
        KiraHeadline(title, style = KiraTheme.typography.title)
    }
}

/** 1 dp rule in the outline colour. */
@Composable
fun KiraHairline(modifier: Modifier = Modifier) {
    Box(modifier.height(1.dp).background(KiraTheme.colors.outline))
}
