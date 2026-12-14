package app.kira.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.kiraBoil
import app.kira.core.designsystem.illustration.rememberTremorFrame
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Phase 2C: the hand tremor of the drawings moves with motion on and stays perfectly still with
 * motion off (Ajustes "Siempre desactivadas" or the system setting).
 */
@OptIn(ExperimentalTestApi::class)
class MotionUiTest : UiTest() {

    // The tremor frame drives the drawing layer only; the test records it in composition.
    private fun tremorFrames(enabled: Boolean): Set<Int> {
        val seen = mutableSetOf<Int>()
        runComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                KiraTheme(motion = KiraMotion(enabled = enabled)) {
                    val frame = rememberTremorFrame()
                    seen += frame.value
                    Box(Modifier.size(40.dp).kiraBoil())
                }
            }
            repeat(6) {
                mainClock.advanceTimeBy(170)
            }
        }
        return seen
    }

    @Test
    fun drawingsTrembleWithMotionOn() {
        assertTrue(tremorFrames(enabled = true).size > 1, "With motion on, the drawing should move between frames")
    }

    @Test
    fun drawingsStayStillWithMotionOff() {
        assertEquals(setOf(0), tremorFrames(enabled = false), "With motion off, the drawing must not move")
    }
}
