package app.kira.core.designsystem.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.staticCompositionLocalOf

val LocalKiraColors = staticCompositionLocalOf { KiraDarkColors }
val LocalKiraTypography = staticCompositionLocalOf { kiraTypography(FontFamily.Default) }
val LocalKiraSpacing = staticCompositionLocalOf { KiraSpacing() }
val LocalKiraShapes = staticCompositionLocalOf { KiraShapes() }
val LocalKiraMotion = staticCompositionLocalOf { KiraMotion() }

/**
 * Root theme. KIRA ships a single dark editorial theme in Phase 1 (ADR-003).
 *
 * A Material 3 colour scheme is also provided, mapped onto the KIRA palette, only so that
 * the few platform primitives we reuse (drawer gestures, ripple) never fall back to purple
 * defaults. No visible component reads from MaterialTheme.
 */
@Composable
fun KiraTheme(
    motion: KiraMotion = KiraMotion(),
    content: @Composable () -> Unit,
) {
    val colors = KiraDarkColors
    val fontFamily = manropeFontFamily()
    val typography = remember(fontFamily) { kiraTypography(fontFamily) }
    val materialScheme = darkColorScheme(
        primary = colors.accentContainer,
        onPrimary = colors.onAccentContainer,
        secondary = colors.accentDeep,
        background = colors.background,
        onBackground = colors.onBackground,
        surface = colors.background,
        onSurface = colors.onBackground,
        surfaceVariant = colors.surface,
        surfaceContainerHigh = colors.surface,
        outline = colors.outline,
    )
    // The Material 3 calendar (decision E2 of Phase 2B) draws its own text: give it Manrope too.
    val materialTypography = remember(fontFamily) { Typography().withFontFamily(fontFamily) }
    MaterialTheme(colorScheme = materialScheme, typography = materialTypography) {
        CompositionLocalProvider(
            LocalKiraColors provides colors,
            LocalKiraTypography provides typography,
            LocalKiraSpacing provides KiraSpacing(),
            LocalKiraShapes provides KiraShapes(),
            LocalKiraMotion provides motion,
            LocalIndication provides ripple(color = colors.accent),
            LocalTextSelectionColors provides TextSelectionColors(
                handleColor = colors.accent,
                backgroundColor = colors.accent.copy(alpha = 0.35f),
            ),
            content = content,
        )
    }
}

/** Accessors in the style of `MaterialTheme.colorScheme`. */
object KiraTheme {
    val colors: KiraColors
        @Composable @ReadOnlyComposable get() = LocalKiraColors.current
    val typography: KiraTypography
        @Composable @ReadOnlyComposable get() = LocalKiraTypography.current
    val spacing: KiraSpacing
        @Composable @ReadOnlyComposable get() = LocalKiraSpacing.current
    val shapes: KiraShapes
        @Composable @ReadOnlyComposable get() = LocalKiraShapes.current
    val motion: KiraMotion
        @Composable @ReadOnlyComposable get() = LocalKiraMotion.current
}

private fun Typography.withFontFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)
