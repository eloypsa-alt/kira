package app.kira.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme

/**
 * Staggered entrance: content fades in and rises a few pixels, [order] steps of 60 ms apart.
 * With motion disabled the content is simply shown, with no transition at all.
 */
@Composable
fun KiraEntrance(
    order: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val motion = KiraTheme.motion
    if (!motion.enabled) {
        androidx.compose.foundation.layout.Box(modifier) { content() }
        return
    }
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    val delay = order * 60
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = fadeIn(tween(420, delayMillis = delay, easing = KiraMotion.EditorialEasing)) +
            slideInVertically(tween(520, delayMillis = delay, easing = KiraMotion.EditorialEasing)) { it / 6 },
    ) {
        content()
    }
}
