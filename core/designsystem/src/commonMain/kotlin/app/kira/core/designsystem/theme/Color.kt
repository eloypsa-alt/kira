package app.kira.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Raw brand palette, exactly as defined in the KIRA master spec (section 3). */
object KiraPalette {
    val Black = Color(0xFF080808)
    val Yellow = Color(0xFFFFBE59)
    val White = Color(0xFFFFFFFF)
    val Graphite = Color(0xFF242424)
    val Amber = Color(0xFFB77A28)
}

/**
 * Semantic colour roles. Screens and components must use these roles, never the raw palette,
 * so a future light theme or high-contrast mode only has to provide a new [KiraColors].
 */
@Immutable
data class KiraColors(
    val background: Color,
    val surface: Color,
    val onBackground: Color,
    val onBackgroundMuted: Color,
    val onBackgroundSubtle: Color,
    val accent: Color,
    val onAccent: Color,
    val accentDeep: Color,
    val outline: Color,
    /** Validation messages and destructive actions. Above 7:1 on the background. */
    val error: Color,
)

val KiraDarkColors = KiraColors(
    background = KiraPalette.Black,
    surface = KiraPalette.Graphite,
    onBackground = KiraPalette.White,
    // 72% white on #080808 keeps a contrast ratio above 9:1 (WCAG AAA for body text).
    onBackgroundMuted = KiraPalette.White.copy(alpha = 0.72f),
    // Only for decorative strokes and hairlines, never for text.
    onBackgroundSubtle = KiraPalette.White.copy(alpha = 0.16f),
    accent = KiraPalette.Yellow,
    onAccent = KiraPalette.Black,
    accentDeep = KiraPalette.Amber,
    outline = KiraPalette.White.copy(alpha = 0.12f),
    error = Color(0xFFFF9A8A),
)

/**
 * The six colours a user can give to a subject or a project (spec: colour tags). Shown as swatches,
 * never as text colour. The order is the order of the picker.
 */
enum class KiraSwatch(val color: Color) {
    Yellow(KiraPalette.Yellow),
    Amber(KiraPalette.Amber),
    Coral(Color(0xFFE5806B)),
    Sage(Color(0xFF8FA886)),
    Sky(Color(0xFF79A9D6)),
    Lilac(Color(0xFFAB93D9)),
}
