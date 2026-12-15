package app.kira.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import app.kira.core.designsystem.theme.KiraPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The four clay tones of the visual direction (Phase 2D, V1). */
enum class KiraSculptureTone(internal val base: Color) {
    Oliva(KiraPalette.Oliva),
    Mora(KiraPalette.Mora),
    Cereza(KiraPalette.Cereza),
    Crema(KiraPalette.Crema),
}

/**
 * A soft, matte clay form drawn in code (decision V4): an organic outline lit from the top start,
 * a shaded side, a faint rim light and a contact shadow underneath. It is static: decorative only,
 * no motion to stop and nothing to read, so it is hidden from accessibility by the caller's layout.
 */
@Composable
fun KiraSculpture(tone: KiraSculptureTone, modifier: Modifier = Modifier, seed: Int = 0) {
    Canvas(modifier) { drawSculpture(tone.base, seed) }
}

internal fun DrawScope.drawSculpture(base: Color, seed: Int) {
    val body = Size(size.width, size.height * 0.88f)
    val path = sculpturePath(body, SculptureShapes[seed.mod(SculptureShapes.size)])

    // Contact shadow: a flattened dark ellipse under the form.
    drawOval(
        brush = Brush.radialGradient(
            0f to Color.Black.copy(alpha = 0.45f),
            1f to Color.Transparent,
            center = Offset(size.width * 0.5f, size.height * 0.92f),
            radius = size.width * 0.42f,
        ),
        topLeft = Offset(size.width * 0.1f, size.height * 0.82f),
        size = Size(size.width * 0.8f, size.height * 0.18f),
    )

    val light = lerp(base, Color.White, 0.38f)
    val shade = lerp(base, Color.Black, 0.55f)
    // Main volume: light from the top start, falling into shade at the bottom end.
    drawPath(
        path,
        Brush.radialGradient(
            0f to light,
            0.45f to base,
            1f to shade,
            center = Offset(body.width * 0.32f, body.height * 0.28f),
            radius = body.maxDimension * 0.85f,
        ),
    )
    // Soft highlight, as on a matte ceramic surface.
    drawPath(
        path,
        Brush.radialGradient(
            0f to Color.White.copy(alpha = 0.28f),
            1f to Color.Transparent,
            center = Offset(body.width * 0.3f, body.height * 0.22f),
            radius = body.minDimension * 0.32f,
        ),
    )
    // Rim light on the far side, so the form separates from the dark background.
    drawPath(
        path,
        Brush.radialGradient(
            0.7f to Color.Transparent,
            1f to lerp(base, Color.White, 0.2f).copy(alpha = 0.35f),
            center = Offset(body.width * 0.4f, body.height * 0.45f),
            radius = body.maxDimension * 0.62f,
        ),
    )
}

private fun sculpturePath(size: Size, radii: FloatArray): Path {
    val c = Offset(size.width / 2f, size.height / 2f)
    val n = radii.size
    val points = List(n) { i ->
        val a = 2 * PI * i / n - PI / 2
        Offset(
            c.x + (size.width / 2f * radii[i] * cos(a)).toFloat(),
            c.y + (size.height / 2f * radii[i] * sin(a)).toFloat(),
        )
    }
    val path = Path()
    val first = (points[n - 1] + points[0]) / 2f
    path.moveTo(first.x, first.y)
    for (i in 0 until n) {
        val p = points[i]
        val mid = (p + points[(i + 1) % n]) / 2f
        path.quadraticTo(p.x, p.y, mid.x, mid.y)
    }
    path.close()
    return path
}

/** Outlines with gentle lobes, like hand-modelled clay. Ten control radii each. */
private val SculptureShapes = listOf(
    floatArrayOf(0.98f, 0.86f, 1f, 0.92f, 0.74f, 0.96f, 1f, 0.82f, 0.9f, 1f),
    floatArrayOf(0.8f, 1f, 0.94f, 0.7f, 0.98f, 0.9f, 0.76f, 1f, 0.88f, 0.84f),
    floatArrayOf(1f, 0.78f, 0.9f, 1f, 0.86f, 0.72f, 0.96f, 0.9f, 1f, 0.8f),
)
