package app.kira.android.screenshots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.component.KiraAgendaCard
import app.kira.core.designsystem.component.KiraBottomBar
import app.kira.core.designsystem.component.KiraCardTone
import app.kira.core.designsystem.component.KiraDaySummaryCard
import app.kira.core.designsystem.component.KiraEditorialHeader
import app.kira.core.designsystem.component.KiraSpaceCard
import app.kira.core.designsystem.component.KiraTabItem
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraSculpture
import app.kira.core.designsystem.illustration.KiraSculptureTone
import app.kira.core.designsystem.theme.kiraBackdrop

/**
 * Test-only catalog of the organic pieces of Phase 2D (visual direction): editorial cover,
 * sculptures, coloured cards and the floating bottom bar with the glow on the chosen tab.
 * The texts are catalog samples, not app data.
 */
@Composable
fun OrganicCatalog() {
    Column(
        Modifier.fillMaxSize().kiraBackdrop().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KiraEditorialHeader("Hola, Fanny.", subtitle = "Lunes, 14 de diciembre", art = {
            KiraSculpture(KiraSculptureTone.Mora, Modifier.size(150.dp), seed = 0)
        })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KiraSculpture(KiraSculptureTone.Oliva, Modifier.size(72.dp), seed = 1)
            KiraSculpture(KiraSculptureTone.Mora, Modifier.size(72.dp), seed = 2)
            KiraSculpture(KiraSculptureTone.Cereza, Modifier.size(72.dp), seed = 0)
            KiraSculpture(KiraSculptureTone.Crema, Modifier.size(72.dp), seed = 1)
        }
        KiraAgendaCard("Próximo compromiso", "Ejemplo de catálogo", "Tarjeta mora")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KiraDaySummaryCard("3", "Tarjeta oliva", KiraCardTone.Oliva, Modifier.weight(1f))
            KiraDaySummaryCard("1", "Tarjeta cereza", KiraCardTone.Cereza, Modifier.weight(1f), mirrored = true)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KiraSpaceCard("Academic", KiraGlyph.Academic, KiraCardTone.Crema, {}, Modifier.weight(1f))
            KiraSpaceCard("Personal", KiraGlyph.Personal, KiraCardTone.Mora, {}, Modifier.weight(1f))
            KiraSpaceCard("Projects", KiraGlyph.Projects, KiraCardTone.Oliva, {}, Modifier.weight(1f))
            KiraSpaceCard("Ideas", KiraGlyph.Ideas, KiraCardTone.Cereza, {}, Modifier.weight(1f))
        }
        KiraBottomBar(
            items = listOf(
                KiraTabItem("Inicio", KiraGlyph.Home), KiraTabItem("Keep", KiraGlyph.Keep),
                KiraTabItem("Calendar", KiraGlyph.Calendar), KiraTabItem("Plan", KiraGlyph.Plan),
                KiraTabItem("Núcleo", KiraGlyph.Nucleo),
            ),
            selectedIndex = 0,
            onSelect = {},
        )
    }
}
