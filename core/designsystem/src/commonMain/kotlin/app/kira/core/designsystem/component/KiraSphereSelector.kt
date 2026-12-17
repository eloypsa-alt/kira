package app.kira.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraSculpture
import app.kira.core.designsystem.illustration.KiraSculptureTone
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** One choice of [KiraSphereSelector]: its name (read by screen readers) and its ceramic tone. */
@Immutable
data class KiraSphereItem(val label: String, val tone: KiraSculptureTone, val seed: Int = 0)

/**
 * The author's "pelotitas de elección" (Phase 2D, decision V6): ceramic spheres on a diagonal.
 * The sphere in front is the chosen one; the previous waits above on the start side and the next
 * below on the end side. The spheres turn like a wheel: after the last comes the first again.
 * Swiping along the diagonal turns them; tapping a side sphere brings it to the front, so the
 * gesture is never the only way; tapping the front sphere opens it.
 * With animations off the spheres change place without turning.
 */
@Composable
fun KiraSphereSelector(
    items: List<KiraSphereItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    openLabel: String,
    bringForwardLabel: String,
    modifier: Modifier = Modifier,
    frontState: String? = null,
    height: Dp = 300.dp,
    frontSize: Dp = 150.dp,
) {
    if (items.isEmpty()) return
    val motion = KiraTheme.motion
    val count = items.size
    // A continuous "turn" so that going from the last sphere to the first keeps turning forwards.
    var turn by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    LaunchedEffect(selectedIndex, count) {
        val whole = turn.roundToInt()
        turn = whole + circularDelta(wrap(whole, count).toFloat(), selectedIndex, count)
    }
    val position by animateFloatAsState(turn, motion.standard(420), label = "spheres")
    val current by rememberUpdatedState(selectedIndex)
    val select by rememberUpdatedState(onSelect)
    val threshold = with(LocalDensity.current) { 48.dp.toPx() }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(height)
            // Only the horizontal part of the swipe turns the wheel, so a vertical swipe that starts
            // on the spheres still scrolls the screen.
            .pointerInput(items.size, threshold) {
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onDragEnd = {
                        // Towards the start brings the next sphere forward; towards the end, the previous.
                        val step = when {
                            total < -threshold -> 1
                            total > threshold -> -1
                            else -> 0
                        }
                        if (step != 0) select(wrap(current + step, items.size))
                    },
                ) { change, drag ->
                    change.consume()
                    total += drag
                }
            },
    ) {
        val stepX = maxWidth * 0.34f
        val stepY = height * 0.30f
        // Farthest first, so the front sphere is drawn (and hit) on top.
        val visible = items.indices
            .map { it to circularDelta(position, it, count) }
            .filter { (_, rel) -> abs(rel) < 1.6f }
            .sortedByDescending { (_, rel) -> abs(rel) }
        for ((index, rel) in visible) {
            val item = items[index]
            val depth = min(abs(rel), 1f)
            val scale = 1f - 0.42f * depth
            val isFront = index == selectedIndex
            Box(
                Modifier
                    .align(Alignment.Center)
                    .offset(x = stepX * rel, y = stepY * rel)
                    .size(frontSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.4f * depth
                    }
                    .clip(CircleShape)
                    .clickable(
                        onClickLabel = if (isFront) openLabel else bringForwardLabel,
                        role = Role.Button,
                    ) { if (isFront) onOpen(index) else onSelect(index) }
                    .semantics {
                        contentDescription = item.label
                        selected = isFront
                        if (isFront && frontState != null) stateDescription = frontState
                    },
            ) {
                KiraSculpture(item.tone, Modifier.size(frontSize), seed = item.seed)
            }
        }
    }
}

private fun wrap(index: Int, count: Int): Int = ((index % count) + count) % count

/**
 * Signed distance to turn from [from] to [to] the short way round a wheel of [count] spheres:
 * positive means [to] lies ahead. Used both to animate the turn and to place each sphere.
 */
internal fun circularDelta(from: Float, to: Int, count: Int): Float {
    var d = (to - from) % count
    if (d > count / 2f) d -= count
    if (d <= -count / 2f) d += count
    return d
}
