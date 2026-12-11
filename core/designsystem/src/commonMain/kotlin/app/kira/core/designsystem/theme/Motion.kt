package app.kira.core.designsystem.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable

/**
 * Motion policy. Every animated component asks this object for its specs, so turning
 * animations off (system setting today, in-app preference later) disables all of them at once.
 */
@Immutable
data class KiraMotion(val enabled: Boolean = true) {
    fun <T> standard(durationMillis: Int = 320): AnimationSpec<T> =
        if (enabled) tween(durationMillis, easing = EditorialEasing) else snap()

    fun <T> quick(): AnimationSpec<T> = standard(180)

    fun durationOrZero(durationMillis: Int): Int = if (enabled) durationMillis else 0

    companion object {
        /** Fast start, long soft landing: reads like a page settling. */
        val EditorialEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    }
}
