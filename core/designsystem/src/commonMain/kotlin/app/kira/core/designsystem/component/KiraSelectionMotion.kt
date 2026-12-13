package app.kira.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Small bounce when an option becomes selected (Phase 2C): it shrinks a little and springs back,
 * like a marker pressing on paper. Nothing happens on the first draw, only when the selection
 * changes, and nothing at all with motion off.
 */
fun Modifier.kiraSelectBounce(selected: Boolean): Modifier = composed {
    val enabled = KiraTheme.motion.enabled
    val scale = remember { Animatable(1f) }
    val first = remember { booleanArrayOf(true) }
    // Keyed on the selection only: turning motion on must not bounce the option already chosen.
    LaunchedEffect(selected) {
        if (first[0]) {
            first[0] = false
            return@LaunchedEffect
        }
        if (!enabled || !selected) {
            scale.snapTo(1f)
            return@LaunchedEffect
        }
        scale.snapTo(0.88f)
        scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
