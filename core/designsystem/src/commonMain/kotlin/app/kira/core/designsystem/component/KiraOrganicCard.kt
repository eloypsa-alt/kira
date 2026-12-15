package app.kira.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.theme.KiraTheme

/** Fill of an organic card (Phase 2D). Every tone has its own readable content colour. */
enum class KiraCardTone { Surface, Mora, Oliva, Cereza, Crema }

@Composable
@ReadOnlyComposable
fun KiraCardTone.fill(): Color = when (this) {
    KiraCardTone.Surface -> KiraTheme.colors.surface
    KiraCardTone.Mora -> KiraTheme.colors.surfaceMora
    KiraCardTone.Oliva -> KiraTheme.colors.surfaceOliva
    KiraCardTone.Cereza -> KiraTheme.colors.surfaceCereza
    KiraCardTone.Crema -> KiraTheme.colors.surfaceCrema
}

/** Text colour on this tone: crema on every dark fill, the dark base on crema. */
@Composable
@ReadOnlyComposable
fun KiraCardTone.content(): Color =
    if (this == KiraCardTone.Crema) KiraTheme.colors.onSurfaceCrema else KiraTheme.colors.onBackground

/** Secondary text on this tone: 90 % keeps 4.5:1 on the fill and on its lit top (KiraContrastTest). */
@Composable
@ReadOnlyComposable
fun KiraCardTone.contentMuted(): Color = content().copy(alpha = CARD_MUTED_ALPHA)

internal const val CARD_MUTED_ALPHA = 0.9f

/** Lit top of an organic card's gradient; the contrast test checks text against it too. */
internal fun cardTopLight(fill: Color, crema: Boolean): Color = lerp(fill, Color.White, if (crema) 0.18f else 0.07f)

private val OrganicShape = RoundedCornerShape(topStart = 32.dp, topEnd = 14.dp, bottomEnd = 32.dp, bottomStart = 14.dp)
private val OrganicShapeMirrored = RoundedCornerShape(topStart = 14.dp, topEnd = 32.dp, bottomEnd = 14.dp, bottomStart = 32.dp)

/**
 * Organic card of the visual direction: soft asymmetric corners and a matte fill that is a touch
 * lighter at the top, as if lit from above. Replaces the flat panel where a section needs colour.
 */
@Composable
fun KiraOrganicCard(
    modifier: Modifier = Modifier,
    tone: KiraCardTone = KiraCardTone.Surface,
    mirrored: Boolean = false,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: Dp = KiraTheme.spacing.l,
    content: @Composable BoxScope.() -> Unit,
) {
    val fill = tone.fill()
    val top = cardTopLight(fill, tone == KiraCardTone.Crema)
    val shape = if (mirrored) OrganicShapeMirrored else OrganicShape
    var m = modifier.clip(shape).background(Brush.verticalGradient(listOf(top, fill)))
    if (onClick != null) m = m.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
    Box(m.padding(contentPadding), content = content)
}

/**
 * Shortcut to a workspace: a compact coloured card with its glyph and name (decision V3).
 * The whole card is one button named after the workspace.
 */
@Composable
fun KiraSpaceCard(
    title: String,
    glyph: KiraGlyph,
    tone: KiraCardTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 0.82f,
) {
    KiraOrganicCard(
        modifier.aspectRatio(aspectRatio),
        tone = tone,
        onClick = onClick,
        onClickLabel = title,
        contentPadding = 14.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Box(Modifier.clearAndSetSemantics {}) { KiraGlyphIcon(glyph, tone.content(), size = 22.dp) }
            Spacer(Modifier.weight(1f))
            KiraText(title, style = KiraTheme.typography.label, color = tone.content(), maxLines = 1)
        }
    }
}

/**
 * The "Próximo compromiso" card: a small label, a title and a line of detail, with a trailing
 * arrow when it opens something.
 */
@Composable
fun KiraAgendaCard(
    kicker: String,
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    tone: KiraCardTone = KiraCardTone.Mora,
    glyph: KiraGlyph = KiraGlyph.Calendar,
    onClick: (() -> Unit)? = null,
) {
    KiraOrganicCard(modifier.fillMaxWidth(), tone = tone, onClick = onClick, onClickLabel = title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clearAndSetSemantics {}) { KiraGlyphIcon(glyph, tone.content(), size = 24.dp) }
            Spacer(Modifier.size(16.dp))
            Column(Modifier.weight(1f)) {
                KiraText(kicker.uppercase(), style = KiraTheme.typography.micro, color = tone.contentMuted())
                Spacer(Modifier.height(4.dp))
                KiraText(title, style = KiraTheme.typography.subtitle, color = tone.content())
                Spacer(Modifier.height(2.dp))
                KiraText(detail, style = KiraTheme.typography.bodySmall, color = tone.contentMuted())
            }
        }
    }
}

/**
 * One tile of "Tu día": a large value or word and a short caption, on an asymmetric card.
 * Pairs of these sit side by side with different tones and mirrored corners.
 */
@Composable
fun KiraDaySummaryCard(
    value: String,
    caption: String,
    tone: KiraCardTone,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    KiraOrganicCard(modifier, tone = tone, mirrored = mirrored, onClick = onClick, onClickLabel = caption) {
        Column {
            KiraText(value, style = KiraTheme.typography.title, color = tone.content(), maxLines = 1)
            Spacer(Modifier.height(4.dp))
            KiraText(caption, style = KiraTheme.typography.bodySmall, color = tone.contentMuted())
        }
    }
}
