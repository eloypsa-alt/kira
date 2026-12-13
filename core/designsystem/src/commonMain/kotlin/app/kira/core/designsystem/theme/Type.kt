package app.kira.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.kira.core.designsystem.resources.Res
import app.kira.core.designsystem.resources.manrope
import org.jetbrains.compose.resources.Font

/**
 * Manrope is bundled as a single variable font (SIL OFL 1.1, see licenses/OFL-Manrope.txt).
 * Each weight is a [FontVariation] instance of the same file, which keeps the app small and the
 * font available offline from the first launch. It lives in Compose Resources so Android and iOS
 * load the same file (ADR-019); loading a resource font is a composable call.
 */
@Composable
fun manropeFontFamily(): FontFamily = FontFamily(
    manrope(FontWeight.Normal),
    manrope(FontWeight.Medium),
    manrope(FontWeight.SemiBold),
    manrope(FontWeight.Bold),
    manrope(FontWeight.ExtraBold),
)

@Composable
private fun manrope(weight: FontWeight) = Font(
    resource = Res.font.manrope,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val TightLines = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
)

/**
 * Editorial hierarchy: ExtraBold headlines, SemiBold subtitles, Regular content (spec section 3).
 * Yellow micro-texts use [micro] and are always written in upper case by the caller.
 */
@Immutable
data class KiraTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val subtitle: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val micro: TextStyle,
)

/** The KIRA type scale set in [fontFamily] (Manrope inside [KiraTheme]). */
fun kiraTypography(fontFamily: FontFamily): KiraTypography = KiraTypography(
    display = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold,
        fontSize = 52.sp, lineHeight = 54.sp, letterSpacing = (-0.04).em,
        lineHeightStyle = TightLines,
    ),
    headline = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.03).em,
        lineHeightStyle = TightLines,
    ),
    title = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.01).em,
    ),
    subtitle = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 24.sp,
    ),
    body = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    label = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp,
    ),
    micro = TextStyle(
        fontFamily = fontFamily, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.16.em,
    ),
)
