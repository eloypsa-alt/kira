package app.kira.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Raw brand palette of the visual direction approved by the author in Phase 2D (V1, ADR-024).
 * The first five values are the author's reference tones; the rest are accessible variants of the
 * same hues, used only where a colour carries text or a thin stroke.
 */
object KiraPalette {
    val Oscuro = Color(0xFF0B0B0B)
    val Crema = Color(0xFFF4E9DB)
    val Oliva = Color(0xFF6B7A3F)
    val Mora = Color(0xFF3A1532)
    val Cereza = Color(0xFF8E1B1B)

    /** Olive under crema text: 4.7:1. */
    val OlivaHonda = Color(0xFF5F6D38)
    /** Deeper olive for large card fills, so crema text keeps 4.5:1 also on the lit top of the card. */
    val OlivaTarjeta = Color(0xFF48532A)

    /** Olive for text and strokes on the dark background and surfaces: above 6.7:1. */
    val OlivaClara = Color(0xFFA3B068)

    /** Cherry for text and strokes on the dark background and surfaces: above 5.5:1. */
    val CerezaClara = Color(0xFFE87878)

    /** Mulberry for strokes on the dark background and surfaces (never body text). */
    val MoraClara = Color(0xFFC77BB7)

    /** Warm, mulberry-tinted dark for cards and dialogs. */
    val Superficie = Color(0xFF1E1519)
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
    /** Highlights drawn on the background or a surface: selected items, strokes, small marks. */
    val accent: Color,
    /** Filled accent: primary buttons, selected pills, accent panels. Always with [onAccentContainer]. */
    val accentContainer: Color,
    val onAccentContainer: Color,
    /** Secondary highlight (glyphs, kickers). Cherry. */
    val accentDeep: Color,
    /** Third highlight for strokes only (question doodles). Mulberry. */
    val accentSoft: Color,
    /** Coloured card surfaces of the organic layout, each with crema text except [surfaceCrema]. */
    val surfaceMora: Color,
    val surfaceOliva: Color,
    val surfaceCereza: Color,
    val surfaceCrema: Color,
    val onSurfaceCrema: Color,
    val outline: Color,
    /** Validation messages and destructive actions. Above 7:1 on the background and surfaces. */
    val error: Color,
)

val KiraDarkColors = KiraColors(
    background = KiraPalette.Oscuro,
    surface = KiraPalette.Superficie,
    onBackground = KiraPalette.Crema,
    // 72% crema keeps a contrast ratio above 8:1 on the background and the surfaces.
    onBackgroundMuted = KiraPalette.Crema.copy(alpha = 0.72f),
    // Only for decorative strokes and hairlines, never for text.
    onBackgroundSubtle = KiraPalette.Crema.copy(alpha = 0.16f),
    accent = KiraPalette.OlivaClara,
    accentContainer = KiraPalette.OlivaHonda,
    onAccentContainer = KiraPalette.Crema,
    accentDeep = KiraPalette.CerezaClara,
    accentSoft = KiraPalette.MoraClara,
    surfaceMora = KiraPalette.Mora,
    surfaceOliva = KiraPalette.OlivaTarjeta,
    surfaceCereza = KiraPalette.Cereza,
    surfaceCrema = KiraPalette.Crema,
    onSurfaceCrema = KiraPalette.Oscuro,
    outline = KiraPalette.Crema.copy(alpha = 0.12f),
    error = Color(0xFFFF9A8A),
)

/**
 * The six colours a user can give to a subject or a project. They are the user's own choice and
 * are stored by name (`ColorTag`), so Phase 2D keeps them as they were. Shown as swatches, never as
 * text colour. The order is the order of the picker.
 */
enum class KiraSwatch(val color: Color) {
    Yellow(Color(0xFFFFBE59)),
    Amber(Color(0xFFB77A28)),
    Coral(Color(0xFFE5806B)),
    Sage(Color(0xFF8FA886)),
    Sky(Color(0xFF79A9D6)),
    Lilac(Color(0xFFAB93D9)),
}
