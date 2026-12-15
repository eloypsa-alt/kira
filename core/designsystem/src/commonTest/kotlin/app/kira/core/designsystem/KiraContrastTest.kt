package app.kira.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import app.kira.core.designsystem.component.CARD_MUTED_ALPHA
import app.kira.core.designsystem.component.cardTopLight
import app.kira.core.designsystem.theme.BACKDROP_MORA_ALPHA
import app.kira.core.designsystem.theme.KiraDarkColors
import app.kira.core.designsystem.theme.KiraPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Phase 2D (V1): every text and stroke colour of the new palette meets WCAG AA on every background
 * it is drawn on. 4.5:1 for text, 3:1 for strokes and icons.
 */
class KiraContrastTest {
    private val c = KiraDarkColors

    /** The brightest point of the backdrop glow, where text can also sit. */
    private val glow = KiraPalette.Mora.copy(alpha = BACKDROP_MORA_ALPHA).compositeOver(c.background)

    private val darkGrounds = listOf("background" to c.background, "surface" to c.surface, "glow" to glow)

    @Test
    fun textColoursMeetAa() {
        val pairs = buildList {
            for ((name, ground) in darkGrounds) {
                add("onBackground/$name" to (c.onBackground to ground))
                add("onBackgroundMuted/$name" to (c.onBackgroundMuted.compositeOver(ground) to ground))
                add("accent/$name" to (c.accent to ground))
                add("accentDeep/$name" to (c.accentDeep to ground))
                add("error/$name" to (c.error to ground))
            }
            add("onAccentContainer" to (c.onAccentContainer to c.accentContainer))
            add("crema/surfaceMora" to (c.onBackground to c.surfaceMora))
            add("crema/surfaceOliva" to (c.onBackground to c.surfaceOliva))
            add("crema/surfaceCereza" to (c.onBackground to c.surfaceCereza))
            add("onSurfaceCrema" to (c.onSurfaceCrema to c.surfaceCrema))
        }
        assertAll(pairs, minimum = 4.5)
    }

    /** Main and secondary text of every organic card, on its flat fill and on its lit top. */
    @Test
    fun organicCardTextMeetsAa() {
        val cards = listOf(
            Triple("surface", c.surface, c.onBackground),
            Triple("mora", c.surfaceMora, c.onBackground),
            Triple("oliva", c.surfaceOliva, c.onBackground),
            Triple("cereza", c.surfaceCereza, c.onBackground),
            Triple("crema", c.surfaceCrema, c.onSurfaceCrema),
        )
        val pairs = buildList {
            for ((name, fill, text) in cards) {
                val top = cardTopLight(fill, crema = fill == c.surfaceCrema)
                for ((where, ground) in listOf("fill" to fill, "top" to top)) {
                    add("$name/$where" to (text to ground))
                    add("$name/$where/muted" to (text.copy(alpha = CARD_MUTED_ALPHA).compositeOver(ground) to ground))
                }
            }
        }
        assertAll(pairs, minimum = 4.5)
    }

    @Test
    fun strokeColoursMeetNonTextAa() {
        val pairs = darkGrounds.map { (name, ground) -> "accentSoft/$name" to (c.accentSoft to ground) } +
            ("accentContainer/background" to (c.accentContainer to c.background))
        assertAll(pairs, minimum = 3.0)
    }

    private fun assertAll(pairs: List<Pair<String, Pair<Color, Color>>>, minimum: Double) {
        val failures = pairs.mapNotNull { (name, colours) ->
            val ratio = contrast(colours.first, colours.second)
            if (ratio < minimum) "$name = ${(ratio * 100).toInt() / 100.0}" else null
        }
        assertTrue(failures.isEmpty(), "Below $minimum:1: $failures")
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }
}
