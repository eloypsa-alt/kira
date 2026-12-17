package app.kira.core.designsystem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import kotlin.test.assertTrue
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.kira.core.designsystem.component.KiraAgendaCard
import app.kira.core.designsystem.component.KiraBottomBar
import app.kira.core.designsystem.component.KiraCardTone
import app.kira.core.designsystem.component.KiraEditorialHeader
import app.kira.core.designsystem.component.KiraSpaceCard
import app.kira.core.designsystem.component.KiraSphereItem
import app.kira.core.designsystem.component.KiraSphereSelector
import app.kira.core.designsystem.component.KiraTabItem
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.illustration.KiraSculpture
import app.kira.core.designsystem.illustration.KiraSculptureTone
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Organic pieces of Phase 2D, on Android (Robolectric) and on the iOS simulator. */
@OptIn(ExperimentalTestApi::class)
class OrganicComponentsUiTest : UiTest() {

    @Test
    fun spaceAndAgendaCardsAreSingleButtons() = runComposeUiTest {
        var opened = ""
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                Column {
                    // A narrow card, as in the 2x2 grid: full width it is taller than the iPhone test window.
                    KiraSpaceCard(
                        "Academic", KiraGlyph.Academic, KiraCardTone.Oliva,
                        onClick = { opened = "space" }, modifier = Modifier.width(160.dp),
                    )
                    KiraAgendaCard("Próximo", "Clase de Diseño", "10:00", onClick = { opened = "agenda" })
                }
            }
        }
        onNodeWithText("Academic").performClick()
        assertEquals("space", opened)
        onNodeWithText("Clase de Diseño").performClick()
        assertEquals("agenda", opened)
    }

    @Test
    fun sphereSelectorBringsSideSpheresForwardAndOpensTheFrontOne() = runComposeUiTest {
        var chosen by mutableStateOf(0)
        var opened = -1
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraSphereSelector(
                    items = listOf(
                        KiraSphereItem("Academic", KiraSculptureTone.Crema),
                        KiraSphereItem("Personal", KiraSculptureTone.Mora),
                        KiraSphereItem("Projects", KiraSculptureTone.Oliva),
                        KiraSphereItem("Ideas", KiraSculptureTone.Cereza),
                    ),
                    selectedIndex = chosen,
                    onSelect = { chosen = it },
                    onOpen = { opened = it },
                    openLabel = "Abrir",
                    bringForwardLabel = "Traer al frente",
                )
            }
        }
        onNodeWithContentDescription("Academic").assertIsSelected()
        // Only the front sphere and its neighbours are on screen; the wheel turns, so the last is above the first.
        onAllNodesWithContentDescription("Projects").assertCountEquals(0)
        onNodeWithContentDescription("Ideas").assertIsNotSelected().performClick()
        assertEquals(3, chosen)
        onNodeWithContentDescription("Academic").performClick()
        assertEquals(0, chosen)
        onNodeWithContentDescription("Personal").assertIsNotSelected().performClick()
        assertEquals(1, chosen)
        assertEquals(-1, opened)
        onNodeWithContentDescription("Personal").assertIsSelected().performClick()
        assertEquals(1, opened)
        onNodeWithContentDescription("Projects").assertIsDisplayed()
    }

    @Test
    fun verticalSwipeOnTheSpheresStillScrollsTheScreen() = runComposeUiTest {
        val scroll = ScrollState(0)
        var chosen by mutableStateOf(0)
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                Column(Modifier.height(400.dp).verticalScroll(scroll)) {
                    KiraSphereSelector(
                        items = listOf(
                            KiraSphereItem("Academic", KiraSculptureTone.Crema),
                            KiraSphereItem("Personal", KiraSculptureTone.Mora),
                        ),
                        selectedIndex = chosen,
                        onSelect = { chosen = it },
                        onOpen = {},
                        openLabel = "Abrir",
                        bringForwardLabel = "Traer al frente",
                        modifier = Modifier.testTag("spheres"),
                    )
                    Spacer(Modifier.height(800.dp))
                }
            }
        }
        onNodeWithTag("spheres").performTouchInput { swipeUp() }
        assertTrue(scroll.value > 0, "the screen did not scroll")
        assertEquals(0, chosen)
    }

    @Test
    fun editorialHeaderIsAHeadingAndHidesItsArt() = runComposeUiTest {
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraEditorialHeader("Hola, Fanny.", subtitle = "Lunes, 14 de diciembre", art = {
                    KiraSculpture(KiraSculptureTone.Mora, Modifier.size(120.dp))
                })
            }
        }
        onNodeWithText("Hola, Fanny.").assertIsDisplayed()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(1)
    }

    @Test
    fun bottomBarMarksOnlyTheChosenTab() = runComposeUiTest {
        var selected by mutableStateOf(0)
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraBottomBar(
                    items = listOf(KiraTabItem("Inicio", KiraGlyph.Home), KiraTabItem("Keep", KiraGlyph.Keep)),
                    selectedIndex = selected,
                    onSelect = { selected = it },
                )
            }
        }
        onNodeWithText("Inicio").assertIsSelected()
        onNodeWithText("Keep").assertIsNotSelected().performClick()
        onNodeWithText("Keep").assertIsSelected()
        onNodeWithText("Inicio").assertIsNotSelected()
    }
}
