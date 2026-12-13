package app.kira.core.designsystem.component

import app.kira.core.designsystem.illustration.kiraBoil
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraBlob
import app.kira.core.designsystem.illustration.KiraHeart
import app.kira.core.designsystem.illustration.KiraSparkle
import app.kira.core.designsystem.illustration.KiraSpiral
import app.kira.core.designsystem.illustration.KiraStar
import app.kira.core.designsystem.theme.KiraTheme

/** Which hand-drawn ornament an empty state shows. */
enum class KiraOrnament { Star, Heart, Spiral, Sparkle }

/**
 * Designed empty state (spec section 16). It tells the truth about the data: it is shown
 * when there is nothing stored yet, never filled with sample content.
 */
@Composable
fun KiraEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    ornament: KiraOrnament = KiraOrnament.Star,
    kicker: String? = null,
    blobSeed: Int = 0,
) {
    val colors = KiraTheme.colors
    Column(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Box(Modifier.size(width = 120.dp, height = 96.dp)) {
            KiraBlob(colors.surface, Modifier.size(88.dp).align(Alignment.BottomStart), seed = blobSeed)
            val ornamentModifier = Modifier.size(52.dp).align(Alignment.TopEnd).offset(x = (-8).dp).kiraBoil(seed = blobSeed)
            when (ornament) {
                KiraOrnament.Star -> KiraStar(colors.accent, ornamentModifier)
                KiraOrnament.Heart -> KiraHeart(colors.accent, ornamentModifier)
                KiraOrnament.Spiral -> KiraSpiral(colors.accent, ornamentModifier)
                KiraOrnament.Sparkle -> KiraSparkle(colors.accent, ornamentModifier.padding(8.dp))
            }
        }
        Spacer(Modifier.height(KiraTheme.spacing.m))
        if (kicker != null) {
            KiraMicrotext(kicker)
            Spacer(Modifier.height(KiraTheme.spacing.s))
        }
        KiraText(title, style = KiraTheme.typography.title)
        Spacer(Modifier.height(KiraTheme.spacing.xs))
        KiraText(body, style = KiraTheme.typography.bodySmall, color = colors.onBackgroundMuted)
    }
}
