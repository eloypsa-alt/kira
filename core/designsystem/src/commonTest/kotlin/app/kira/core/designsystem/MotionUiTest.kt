package app.kira.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.kiraBoil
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

    private fun boilPositions(enabled: Boolean): Set<Any> {
        val seen = mutableSetOf<Any>()
        runComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                KiraTheme(motion = KiraMotion(enabled = enabled)) {
                    Box(Modifier.size(40.dp).testTag("doodle").kiraBoil(seed = 0))
                }
            }
            repeat(6) {
                mainClock.advanceTimeBy(170)
                waitForIdle()
                seen += onNodeWithTag("doodle").getBoundsInRoot()
            }
        }
        return seen
    }

    @Test
    fun drawingsTrembleWithMotionOn() {
        assertTrue(boilPositions(enabled = true).size > 1, "With motion on, the drawing should move between frames")
    }

    @Test
    fun drawingsStayStillWithMotionOff() {
        assertEquals(1, boilPositions(enabled = false).size, "With motion off, the drawing must not move")
    }
}
