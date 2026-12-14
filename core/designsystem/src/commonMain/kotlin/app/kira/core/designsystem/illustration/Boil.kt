package app.kira.core.designsystem.illustration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import app.kira.core.designsystem.theme.KiraTheme
import kotlinx.coroutines.delay

/*
 * Line-boil for any drawing (Phase 2C, author's request: "que las líneas de la pantalla principal,
 * selecciones y demás se puedan movilizar"). The dialog sketches (SketchDoodles.kt) redraw their
 * strokes; the older ornaments (spiral, scribble, sparkle, glyphs, hairlines) instead get a tiny
 * hand tremor: a fixed shift of a fraction of a dp and a fraction of a degree that changes about
 * six times per second. It only touches the drawing layer, so nothing recomposes and layout never
 * moves. With motion off (Ajustes or the system setting) the drawing stays still.
 */

private const val TREMOR_FRAMES = 3
private const val TREMOR_FRAME_MS = 160L

// Per frame: x shift, y shift (dp) and rotation (degrees). Frame 0 is the still drawing.
private val SHIFT = arrayOf(
    floatArrayOf(0f, 0f, 0f),
    floatArrayOf(0.5f, -0.4f, 0.6f),
    floatArrayOf(-0.4f, 0.5f, -0.5f),
)

/** The current tremor frame as a [State], read only inside the drawing layer. Always 0 with motion off. */
@Composable
fun rememberTremorFrame(): State<Int> {
    val enabled = KiraTheme.motion.enabled
    val frame = remember { mutableIntStateOf(0) }
    LaunchedEffect(enabled) {
        frame.intValue = 0
        if (!enabled) return@LaunchedEffect
        // A timer rather than the frame clock: a never-ending withFrameMillis loop keeps Compose
        // "busy" forever, so Espresso and uiautomator never see the app idle (Phase 2C review,
        // MainActivityStartupTest). Six wake-ups a second, cancelled when the drawing leaves.
        while (true) {
            delay(TREMOR_FRAME_MS)
            frame.intValue = (frame.intValue + 1) % TREMOR_FRAMES
        }
    }
    return frame
}

/**
 * Makes a decorative drawing tremble like a hand-drawn cartoon. [seed] offsets the cycle so that
 * neighbouring drawings do not move in step. Use it only on decoration, never on text or on a
 * touch target.
 */
fun Modifier.kiraBoil(seed: Int = 0): Modifier = composed {
    val frame = rememberTremorFrame()
    if (!KiraTheme.motion.enabled) return@composed Modifier
    graphicsLayer {
        val s = SHIFT[(frame.value + seed) % TREMOR_FRAMES]
        translationX = s[0] * density
        translationY = s[1] * density
        rotationZ = s[2]
    }
}
