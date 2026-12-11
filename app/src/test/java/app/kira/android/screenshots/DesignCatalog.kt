package app.kira.android.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kira.core.designsystem.component.KiraBottomBar
import app.kira.core.designsystem.component.KiraButton
import app.kira.core.designsystem.component.KiraButtonStyle
import app.kira.core.designsystem.component.KiraEmptyState
import app.kira.core.designsystem.component.KiraEntrance
import app.kira.core.designsystem.component.KiraHairline
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraIconButton
import app.kira.core.designsystem.component.KiraListRow
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraOrnament
import app.kira.core.designsystem.component.KiraPanel
import app.kira.core.designsystem.component.KiraPanelTone
import app.kira.core.designsystem.component.KiraSectionHeader
import app.kira.core.designsystem.component.KiraTabItem
import app.kira.core.designsystem.component.KiraTag
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.component.KiraTopBar
import app.kira.core.designsystem.illustration.KiraBlob
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraGlyphIcon
import app.kira.core.designsystem.illustration.KiraHeart
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.illustration.KiraSparkle
import app.kira.core.designsystem.illustration.KiraSpiral
import app.kira.core.designsystem.illustration.KiraStar
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.designsystem.theme.Manrope

/**
 * Test-only catalog: the five Manrope weights, the type scale, the ten components in their
 * states and the illustrations. It is the direct visual check of typography and components.
 */
@Composable
fun DesignCatalog() {
    val colors = KiraTheme.colors
    val type = KiraTheme.typography
    Column(
        Modifier.fillMaxSize().background(colors.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Manrope weights.
        listOf(
            FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold,
        ).forEach { weight ->
            BasicText(
                "Manrope ${weight.weight} · Keep. Guarda. Anote.",
                style = TextStyle(fontFamily = Manrope, fontWeight = weight, fontSize = 16.sp, color = colors.onBackground),
            )
        }
        KiraHairline()
        // Type scale.
        KiraText("Display", style = type.display)
        KiraText("Headline", style = type.headline)
        KiraText("Title", style = type.title)
        KiraText("Subtitle", style = type.subtitle)
        KiraText("Body: everything has a place.", style = type.body)
        KiraText("Body small", style = type.bodySmall)
        KiraText("Label", style = type.label)
        KiraText("Micro", style = type.micro)
        KiraHeadline("KiraHeadline")
        KiraMicrotext("KiraMicrotext")
        KiraHairline()
        // Buttons and tag.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KiraButton("Primary", onClick = {})
            KiraButton("Outline", onClick = {}, style = KiraButtonStyle.Outline, trailingGlyph = KiraGlyph.Arrow)
            KiraButton("Disabled", onClick = {}, enabled = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KiraIconButton(KiraGlyph.Menu, contentDescription = "Menu", onClick = {})
            KiraIconButton(KiraGlyph.Close, contentDescription = "Close", onClick = {})
            KiraTag("Tag")
        }
        // Rows.
        KiraListRow("List row", KiraGlyph.Inbox, onClick = {}, caption = "Caption")
        KiraListRow("Selected row", KiraGlyph.Focus, onClick = {}, selected = true)
        // Panels.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KiraPanel(Modifier.width(110.dp).height(56.dp)) { KiraText("Graphite") }
            KiraPanel(Modifier.width(110.dp).height(56.dp), tone = KiraPanelTone.Accent) { KiraText("Accent") }
            KiraPanel(Modifier.width(110.dp).height(56.dp), tone = KiraPanelTone.Outline, mirrored = true) { KiraText("Outline") }
        }
        KiraSectionHeader("01", "Section header", kicker = "Kicker")
        KiraEntrance(0) { KiraText("KiraEntrance (motion off)") }
        KiraEmptyState(title = "Empty state", body = "Nothing here yet.", ornament = KiraOrnament.Spiral, kicker = "Kicker")
        KiraTopBar(navigationGlyph = KiraGlyph.Menu, navigationLabel = "Menu", onNavigationClick = {}, trailingMicrotext = "Top bar")
        KiraBottomBar(
            items = listOf(
                KiraTabItem("Inicio", KiraGlyph.Home), KiraTabItem("Keep", KiraGlyph.Keep),
                KiraTabItem("Calendar", KiraGlyph.Calendar), KiraTabItem("Plan", KiraGlyph.Plan),
                KiraTabItem("Núcleo", KiraGlyph.Nucleo),
            ),
            selectedIndex = 0,
            onSelect = {},
        )
        // Illustrations and glyphs.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KiraSparkle(colors.accent, Modifier.size(32.dp))
            KiraStar(colors.accent, Modifier.size(32.dp))
            KiraHeart(colors.accent, Modifier.size(32.dp))
            KiraSpiral(colors.accent, Modifier.size(32.dp))
            KiraBlob(colors.accentDeep, Modifier.size(32.dp))
            KiraScribble(colors.accent, Modifier.width(64.dp).height(14.dp))
        }
        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KiraGlyph.entries.forEach { KiraGlyphIcon(it, colors.onBackground) }
        }
    }
}
