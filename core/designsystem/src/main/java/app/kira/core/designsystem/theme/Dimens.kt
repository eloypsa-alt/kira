package app.kira.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Generous editorial spacing scale. */
@Immutable
data class KiraSpacing(
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 16.dp,
    val l: Dp = 24.dp,
    val xl: Dp = 40.dp,
    val xxl: Dp = 64.dp,
    /** Horizontal page margin. */
    val gutter: Dp = 24.dp,
    /** Extra left indent used for asymmetric compositions. */
    val offset: Dp = 48.dp,
)

/**
 * Shapes are deliberately asymmetric: large radii on opposite corners, near-square on the others.
 * This is what separates a KIRA panel from a generic Material card.
 */
@Immutable
data class KiraShapes(
    val panel: RoundedCornerShape = RoundedCornerShape(
        topStart = 28.dp, topEnd = 6.dp, bottomEnd = 28.dp, bottomStart = 6.dp,
    ),
    val panelMirrored: RoundedCornerShape = RoundedCornerShape(
        topStart = 6.dp, topEnd = 28.dp, bottomEnd = 6.dp, bottomStart = 28.dp,
    ),
    val pill: RoundedCornerShape = RoundedCornerShape(percent = 50),
    val tag: RoundedCornerShape = RoundedCornerShape(
        topStart = 10.dp, topEnd = 2.dp, bottomEnd = 10.dp, bottomStart = 2.dp,
    ),
)
