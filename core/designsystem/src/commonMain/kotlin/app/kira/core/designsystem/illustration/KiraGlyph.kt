package app.kira.core.designsystem.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * KIRA's own icon set, drawn on a 24-unit grid with a single round stroke. Using our own
 * glyphs (instead of the Material icon font) keeps the line weight consistent with the
 * doodles and avoids the 10+ MB material-icons-extended dependency.
 */
enum class KiraGlyph {
    Home, Keep, Calendar, Plan, Nucleo,
    Academic, Personal, Projects, Ideas,
    Inbox, Alert, Focus, Progress,
    Menu, Back, Arrow, Close,
    Settings,
}

/**
 * Decorative by design: the caller is responsible for exposing a text label (tabs, rows and
 * buttons always carry visible text), so the glyph has no content description of its own.
 */
@Composable
fun KiraGlyphIcon(
    glyph: KiraGlyph,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Float, y: Float) = Offset(x * u, y * u)
        fun poly(vararg pts: Float, close: Boolean = false) {
            val path = Path()
            var i = 0
            while (i < pts.size) {
                val o = p(pts[i], pts[i + 1])
                if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                i += 2
            }
            if (close) path.close()
            drawPath(path, color, style = stroke)
        }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)
        fun circle(cx: Float, cy: Float, r: Float, fill: Boolean = false) =
            if (fill) drawCircle(color, r * u, p(cx, cy))
            else drawCircle(color, r * u, p(cx, cy), style = stroke)
        fun roundRect(l: Float, t: Float, r: Float, b: Float, radius: Float) = drawRoundRect(
            color, topLeft = p(l, t), size = Size((r - l) * u, (b - t) * u),
            cornerRadius = CornerRadius(radius * u), style = stroke,
        )

        when (glyph) {
            KiraGlyph.Home -> {
                poly(4f, 11f, 12f, 4f, 20f, 11f)
                poly(6.5f, 9.5f, 6.5f, 20f, 17.5f, 20f, 17.5f, 9.5f)
                line(10.5f, 20f, 10.5f, 15f)
            }
            KiraGlyph.Keep -> {
                poly(6f, 3f, 14f, 3f, 18f, 7f, 18f, 21f, 6f, 21f, close = true)
                line(9f, 11f, 15f, 11f)
                line(9f, 15f, 13f, 15f)
            }
            KiraGlyph.Calendar -> {
                roundRect(4f, 6f, 20f, 20f, 2.5f)
                line(4f, 10.5f, 20f, 10.5f)
                line(8.5f, 3.5f, 8.5f, 7.5f)
                line(15.5f, 3.5f, 15.5f, 7.5f)
                circle(15f, 15.5f, 1.2f, fill = true)
            }
            KiraGlyph.Plan -> {
                roundRect(4f, 4f, 20f, 20f, 3.5f)
                poly(8f, 12.5f, 11f, 15.5f, 16.5f, 9f)
            }
            KiraGlyph.Nucleo -> {
                circle(12f, 12f, 8.5f)
                circle(12f, 12f, 4.5f)
                circle(12f, 12f, 1.4f, fill = true)
            }
            KiraGlyph.Academic -> {
                poly(2.5f, 9f, 12f, 4.5f, 21.5f, 9f, 12f, 13.5f, close = true)
                poly(6.5f, 11f, 6.5f, 16f, 12f, 19f, 17.5f, 16f, 17.5f, 11f)
            }
            KiraGlyph.Personal -> {
                circle(12f, 8f, 4f)
                val body = Path().apply {
                    val a = p(4.5f, 21f); val c = p(12f, 10.5f); val b = p(19.5f, 21f)
                    moveTo(a.x, a.y); quadraticTo(c.x, c.y, b.x, b.y)
                }
                drawPath(body, color, style = stroke)
            }
            KiraGlyph.Projects -> poly(3f, 6.5f, 9.5f, 6.5f, 11.5f, 9f, 21f, 9f, 21f, 19f, 3f, 19f, close = true)
            KiraGlyph.Ideas -> {
                circle(12f, 10f, 6f)
                line(9.5f, 18.5f, 14.5f, 18.5f)
                line(10.5f, 21.5f, 13.5f, 21.5f)
            }
            KiraGlyph.Inbox -> {
                poly(3f, 13f, 6.5f, 5f, 17.5f, 5f, 21f, 13f, 21f, 19f, 3f, 19f, close = true)
                poly(3f, 13f, 8f, 13f, 9.5f, 15.5f, 14.5f, 15.5f, 16f, 13f, 21f, 13f)
            }
            KiraGlyph.Alert -> {
                val bell = Path().apply {
                    val a = p(6f, 17f); val b = p(6f, 11f); val c1 = p(6f, 4.5f); val m = p(12f, 4.5f)
                    val c2 = p(18f, 4.5f); val d = p(18f, 11f); val e = p(18f, 17f)
                    moveTo(a.x, a.y); lineTo(b.x, b.y)
                    quadraticTo(c1.x, c1.y, m.x, m.y); quadraticTo(c2.x, c2.y, d.x, d.y)
                    lineTo(e.x, e.y)
                }
                drawPath(bell, color, style = stroke)
                line(4f, 17f, 20f, 17f)
                line(10f, 20.5f, 14f, 20.5f)
            }
            KiraGlyph.Focus -> {
                circle(12f, 12f, 8.5f)
                line(12f, 12f, 12f, 7f)
                line(12f, 12f, 15.5f, 14f)
            }
            KiraGlyph.Progress -> {
                poly(3f, 18f, 9f, 12f, 13f, 15f, 21f, 6.5f)
                poly(16f, 6.5f, 21f, 6.5f, 21f, 11.5f)
            }
            KiraGlyph.Menu -> {
                line(4f, 7f, 20f, 7f)
                line(4f, 12.5f, 16f, 12.5f)
                line(4f, 18f, 11f, 18f)
            }
            KiraGlyph.Back -> {
                line(5f, 12f, 19f, 12f)
                poly(11f, 6f, 5f, 12f, 11f, 18f)
            }
            KiraGlyph.Arrow -> {
                line(5f, 12f, 19f, 12f)
                poly(13f, 6f, 19f, 12f, 13f, 18f)
            }
            KiraGlyph.Close -> {
                line(6f, 6f, 18f, 18f)
                line(18f, 6f, 6f, 18f)
            }
            KiraGlyph.Settings -> {
                // Three sliders: adjustable, not mechanical (no cog).
                line(4f, 6.5f, 20f, 6.5f)
                line(4f, 12f, 20f, 12f)
                line(4f, 17.5f, 20f, 17.5f)
                circle(9f, 6.5f, 2.2f, fill = true)
                circle(15.5f, 12f, 2.2f, fill = true)
                circle(7f, 17.5f, 2.2f, fill = true)
            }
        }
    }
}

