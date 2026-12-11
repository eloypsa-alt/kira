package app.kira.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Hand-drawn editorial ornaments: stars, hearts, spirals and organic shapes (spec section 3).
 * They are drawn in code instead of shipped as bitmaps so they stay crisp at any density,
 * take the theme colour and cost no APK weight. All of them are purely decorative and are
 * therefore invisible to accessibility services (Canvas has no semantics by default).
 */

private fun DrawScope.handStroke(width: Dp) = Stroke(
    width = width.toPx(),
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

/** Four-pointed sparkle, filled. Used as a bullet and as a "new" marker. */
@Composable
fun KiraSparkle(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val pinch = 0.16f
        val path = Path().apply {
            moveTo(c.x, 0f)
            quadraticTo(c.x + w * pinch, c.y - h * pinch, w, c.y)
            quadraticTo(c.x + w * pinch, c.y + h * pinch, c.x, h)
            quadraticTo(c.x - w * pinch, c.y + h * pinch, 0f, c.y)
            quadraticTo(c.x - w * pinch, c.y - h * pinch, c.x, 0f)
            close()
        }
        drawPath(path, color)
    }
}

/** Five-pointed outline star with slightly uneven arms, like a marker doodle. */
@Composable
fun KiraStar(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.dp) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension / 2f * 0.94f
        val inner = outer * 0.44f
        // Small, fixed irregularities give the star a hand-drawn feel without randomness.
        val wobble = floatArrayOf(1f, 0.93f, 1.04f, 0.96f, 1.02f)
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer * wobble[i / 2] else inner
            val a = -PI / 2 + i * PI / 5
            val p = Offset(c.x + (r * cos(a)).toFloat(), c.y + (r * sin(a)).toFloat())
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        path.close()
        drawPath(path, color, style = handStroke(strokeWidth))
    }
}

/** Heart outline. */
@Composable
fun KiraHeart(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.dp) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.9f)
            cubicTo(w * 0.1f, h * 0.62f, -w * 0.02f, h * 0.3f, w * 0.22f, h * 0.14f)
            cubicTo(w * 0.36f, h * 0.05f, w * 0.48f, h * 0.16f, w * 0.5f, h * 0.3f)
            cubicTo(w * 0.53f, h * 0.14f, w * 0.66f, h * 0.04f, w * 0.8f, h * 0.13f)
            cubicTo(w * 1.03f, h * 0.3f, w * 0.88f, h * 0.64f, w * 0.5f, h * 0.9f)
        }
        drawPath(path, color, style = handStroke(strokeWidth))
    }
}

/** Open Archimedean spiral. */
@Composable
fun KiraSpiral(
    color: Color,
    modifier: Modifier = Modifier,
    turns: Float = 2.75f,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension / 2f * 0.95f
        val maxAngle = turns * 2f * PI.toFloat()
        val steps = (turns * 48).toInt().coerceAtLeast(24)
        val path = Path()
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val a = t * maxAngle
            val r = maxR * t
            val x = c.x + r * cos(a)
            val y = c.y + r * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = handStroke(strokeWidth))
    }
}

/**
 * Organic closed shape. [seed] picks one of several deterministic silhouettes so that
 * a screen always draws the same blob between recompositions.
 */
@Composable
fun KiraBlob(color: Color, modifier: Modifier = Modifier, seed: Int = 0) {
    Canvas(modifier) {
        val radii = BlobShapes[Math.floorMod(seed, BlobShapes.size)]
        val c = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension / 2f
        val n = radii.size
        val points = List(n) { i ->
            val a = 2 * PI * i / n - PI / 2
            Offset(
                c.x + (base * radii[i] * cos(a)).toFloat() * size.width / size.minDimension,
                c.y + (base * radii[i] * sin(a)).toFloat() * size.height / size.minDimension,
            )
        }
        val path = Path()
        // Smooth closed curve through the points using midpoints as anchors.
        val first = (points[n - 1] + points[0]) / 2f
        path.moveTo(first.x, first.y)
        for (i in 0 until n) {
            val p = points[i]
            val next = points[(i + 1) % n]
            val mid = (p + next) / 2f
            path.quadraticTo(p.x, p.y, mid.x, mid.y)
        }
        path.close()
        drawPath(path, color)
    }
}

private val BlobShapes = listOf(
    floatArrayOf(0.92f, 1f, 0.84f, 0.96f, 0.78f, 0.9f, 1f, 0.86f),
    floatArrayOf(1f, 0.8f, 0.95f, 0.88f, 1f, 0.76f, 0.9f, 0.94f),
    floatArrayOf(0.86f, 0.98f, 0.9f, 0.74f, 0.96f, 1f, 0.82f, 0.92f),
)

/** Loose wavy underline, used under headlines and the selected tab. */
@Composable
fun KiraScribble(color: Color, modifier: Modifier = Modifier, strokeWidth: Dp = 2.5.dp) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val mid = h / 2f
        val path = Path().apply {
            moveTo(0f, mid + h * 0.12f)
            cubicTo(w * 0.25f, mid - h * 0.38f, w * 0.45f, mid + h * 0.42f, w * 0.7f, mid - h * 0.08f)
            quadraticTo(w * 0.86f, mid - h * 0.3f, w, mid + h * 0.04f)
        }
        drawPath(path, color, style = handStroke(strokeWidth))
    }
}
