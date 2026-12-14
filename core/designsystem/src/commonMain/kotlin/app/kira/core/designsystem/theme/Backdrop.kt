package app.kira.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.max

/**
 * The dark background with depth of the visual direction (Phase 2D, V1): a soft mulberry light from
 * the top end and a faint olive glow from the bottom start, over the dark base. It is static, so it
 * costs nothing while the screen is idle.
 *
 * Contrast is checked against the brightest glow point (mulberry at 55% over the base, #251020):
 * crema 14.9:1, olive highlight 7.6:1, cherry highlight 6.3:1 (KiraContrastTest).
 */
@Composable
fun Modifier.kiraBackdrop(): Modifier {
    val base = KiraTheme.colors.background
    return background(base).drawBehind {
        val reach = max(size.width, size.height)
        drawRect(
            Brush.radialGradient(
                0f to KiraPalette.Mora.copy(alpha = BACKDROP_MORA_ALPHA),
                1f to Color.Transparent,
                center = Offset(size.width, 0f),
                radius = reach * 0.85f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                0f to KiraPalette.Oliva.copy(alpha = BACKDROP_OLIVA_ALPHA),
                1f to Color.Transparent,
                center = Offset(0f, size.height),
                radius = reach * 0.7f,
            ),
        )
    }
}

internal const val BACKDROP_MORA_ALPHA = 0.55f
internal const val BACKDROP_OLIVA_ALPHA = 0.22f
