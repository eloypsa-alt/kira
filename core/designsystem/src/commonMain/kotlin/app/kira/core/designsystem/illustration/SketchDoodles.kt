package app.kira.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.theme.KiraTheme
import kotlinx.coroutines.delay

/*
 * Cartoon sketches (author's request, Phase 2B): marker doodles that "boil" like a hand-drawn
 * animation. The same drawing is traced three times with tiny, fixed differences and the frames
 * alternate a few times per second, the classic line-boil of 2D cartoons. With motion disabled
 * (Ajustes or the system setting) the drawing stays on its first frame. Decorative only: Canvas
 * has no semantics, so screen readers skip them.
 */

/** Number of frames of the line-boil cycle. */
private const val BOIL_FRAMES = 3

/** Milliseconds each frame stays on screen: slow enough to feel drawn, not jittery. */
private const val BOIL_FRAME_MS = 160L

/** The current line-boil frame, 0 when motion is off. */
@Composable
fun rememberBoilFrame(): Int {
    val enabled = KiraTheme.motion.enabled
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(enabled) {
        frame = 0
        if (!enabled) return@LaunchedEffect
        while (true) {
            delay(BOIL_FRAME_MS)
            frame = (frame + 1) % BOIL_FRAMES
        }
    }
    return frame
}

// Fixed offsets, in units of the 24-unit grid, per frame and per point: hand tremor without randomness.
private val TREMOR = arrayOf(
    floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
    floatArrayOf(0.35f, -0.25f, -0.3f, 0.2f, 0.25f, 0.3f, -0.2f, -0.35f),
    floatArrayOf(-0.25f, 0.3f, 0.2f, -0.35f, -0.3f, -0.2f, 0.35f, 0.25f),
)

private class Sketch(private val scope: DrawScope, private val frame: Int, private val color: Color, width: Dp) {
    private val u = scope.size.minDimension / 24f
    private val stroke = with(scope) { Stroke(width = width.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round) }

    private fun pt(x: Float, y: Float, i: Int): Offset {
        val t = TREMOR[frame % BOIL_FRAMES]
        return Offset((x + t[i % t.size]) * u, (y + t[(i + 3) % t.size]) * u)
    }

    /** A wobbly polyline through the given (x, y) pairs, each joint bent by a quadratic curve. */
    fun line(vararg xy: Float, close: Boolean = false) {
        val path = Path()
        val n = xy.size / 2
        for (k in 0 until n) {
            val p = pt(xy[2 * k], xy[2 * k + 1], k)
            if (k == 0) {
                path.moveTo(p.x, p.y)
            } else {
                val prev = pt(xy[2 * k - 2], xy[2 * k - 1], k - 1)
                // Control point nudged sideways: strokes are never perfectly straight.
                val c = Offset((prev.x + p.x) / 2f + 0.4f * u, (prev.y + p.y) / 2f - 0.4f * u)
                path.quadraticTo(c.x, c.y, p.x, p.y)
            }
        }
        if (close) path.close()
        scope.drawPath(path, color, style = stroke)
    }

    fun dot(x: Float, y: Float, r: Float, i: Int) = scope.drawCircle(color, r * u, pt(x, y, i))
}

/** A big hand-drawn exclamation mark with three "shock" strokes around it. */
@Composable
fun KiraSketchExclamation(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 3.2.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(12.4f, 2.5f, 11.6f, 9.5f, 11.9f, 15.5f)
            dot(11.9f, 20.3f, 1.9f, 4)
            // Shock lines.
            line(5f, 4.5f, 7.2f, 7.5f)
            line(3.2f, 11f, 6.4f, 11.6f)
            line(19f, 4.5f, 16.8f, 7.5f)
        }
    }
}

/** A rough warning triangle with an exclamation inside, as if drawn with a marker. */
@Composable
fun KiraSketchWarning(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.2.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(12f, 3f, 21.5f, 20f, 2.5f, 20.3f, close = true)
            line(12f, 9f, 11.8f, 14.2f)
            dot(11.9f, 17.2f, 1.1f, 2)
        }
    }
}

/** A wobbly question mark with two small "thinking" dashes: for questions that are not dangerous. */
@Composable
fun KiraSketchQuestion(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 3.2.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(7f, 7.5f, 8.5f, 3.6f, 12.5f, 2.5f, 16.4f, 4.2f, 16.8f, 8f, 12.2f, 11.4f, 12f, 15f)
            dot(12f, 20f, 1.9f, 5)
            line(3f, 12f, 4.6f, 10.4f)
            line(19.6f, 13.2f, 21.4f, 14.6f)
        }
    }
}

/** A loose spiral, like a pen doodle in a margin. */
@Composable
fun KiraSketchSwirl(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.2.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(12f, 12f, 14f, 11f, 14.5f, 14f, 11f, 16f, 8f, 13f, 9f, 8.5f, 13.5f, 6.5f, 18.5f, 9f, 19.5f, 14.5f, 16.5f, 19.5f, 10.5f, 21f)
        }
    }
}

/** A small calendar page with one day circled twice, as if marked with a marker. */
@Composable
fun KiraSketchCalendarPage(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.4.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(3f, 5.5f, 21f, 5f, 21.3f, 21f, 3.2f, 21.3f, close = true)
            line(3.2f, 9.5f, 21f, 9.2f)
            // Rings on top of the page.
            line(8f, 2.5f, 8f, 7f)
            line(16f, 2.5f, 16f, 7f)
            // Other days as short ticks, and one day circled with a quick marker loop.
            line(5.6f, 13.2f, 7.4f, 13.2f)
            line(5.6f, 17.6f, 7.4f, 17.6f)
            dot(14.5f, 15.4f, 0.9f, 2)
            line(11.6f, 14.0f, 13.2f, 12.6f, 15.7f, 12.4f, 17.9f, 13.6f, 18.7f, 15.8f, 17.6f, 18.0f, 15.0f, 19.2f, 11.9f, 18.7f, 9.7f, 16.7f, 9.6f, 13.9f, 11.8f, 11.5f)
        }
    }
}

/** A pencil drawn at an angle, with a tiny scribble coming out of its tip. */
@Composable
fun KiraSketchPencil(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.2.dp) {
    val frame = rememberBoilFrame()
    Canvas(modifier) {
        Sketch(this, frame, color, strokeWidth).apply {
            line(17f, 2.5f, 21.5f, 7f, 8.5f, 20f, 4f, 15.5f, close = true)
            line(4f, 15.5f, 2.5f, 21.5f, 8.5f, 20f)
            line(14.5f, 5f, 19f, 9.5f)
            line(2f, 23f, 5f, 22.2f, 7f, 23.2f)
        }
    }
}
