package app.kira.android.presentation.shell

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasContentDescription
import app.kira.android.presentation.home.HomeTestTags
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.kira.android.UiTest
import app.kira.android.navigation.TopLevelDestination
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.testAppContainer
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Exercises the real navigation graph: on the JVM with Robolectric and on the iOS simulator. */
@OptIn(ExperimentalTestApi::class)
class KiraAppNavigationTest : UiTest() {

    private fun ComposeUiTest.showApp(shellState: KiraShellState? = null, showBottomBar: Boolean = true) {
        val (container, _) = testAppContainer()
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) {
                    KiraApp(shellState = shellState ?: KiraShellState(), showBottomBar = showBottomBar)
                }
            }
        }
    }

    @Test
    fun startsOnInicio() = runComposeUiTest {
        showApp()
        tab("Inicio").assertIsSelected()
        onNodeWithText("PRÓXIMO COMPROMISO").assertIsDisplayed()
    }

    @Test
    fun bottomBarSwitchesTabs() = runComposeUiTest {
        val shell = KiraShellState()
        showApp(shell)
        tab("Keep").performClick()
        onNodeWithText("NOTAS · EDITOR").assertIsDisplayed()
        tab("Keep").assertIsSelected()
        // D2: the shell state reflects the chosen tab, ready for a native iOS tab bar.
        assertEquals(TopLevelDestination.Keep, shell.currentTab.value)

        tab("Núcleo").performClick()
        onNodeWithText("ARCHIVOS · SEMESTRES").assertIsDisplayed()
        assertEquals(TopLevelDestination.Nucleo, shell.currentTab.value)
    }

    @Test
    fun shellStateDrivesTabsWithoutComposeBar() = runComposeUiTest {
        // D2: with the Compose bar hidden (a future native iOS tab bar), the shell state alone
        // switches tabs and reports the current one.
        val shell = KiraShellState()
        showApp(shell, showBottomBar = false)
        onAllNodesWithTag(KiraTestTags.BottomBar).assertCountEquals(0)
        assertEquals(TopLevelDestination.Home, shell.currentTab.value)

        runOnIdle { shell.select(TopLevelDestination.Plan) }
        onNodeWithText("TAREAS · OBJETIVOS").assertIsDisplayed()
        assertEquals(TopLevelDestination.Plan, shell.currentTab.value)
    }

    @Test
    fun drawerOpensWorkspaceAndBackReturns() = runComposeUiTest {
        showApp()
        onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, "Academic").performClick()
        onNodeWithText("ESTUDIO").assertIsDisplayed()

        onNodeWithContentDescription("Volver").performClick()
        onNodeWithText("PRÓXIMO COMPROMISO").assertIsDisplayed()
    }

    @Test
    fun drawerOpensTool() = runComposeUiTest {
        showApp()
        onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, "Focus").performScrollTo().performClick()
        onNodeWithText("CONCENTRACIÓN").assertIsDisplayed()
    }

    @Test
    fun sectionNotReadyOffersTheSpacesThatWork() = runComposeUiTest {
        showApp()
        tab("Keep").performClick()
        onNodeWithText("Mientras tanto").performScrollTo().assertIsDisplayed()
        onAllNodesWithText("Academic")
            .filterToOne(!hasAnyAncestor(hasTestTag(KiraTestTags.Drawer)))
            .performScrollTo()
            .performClick()
        onNodeWithText("ESTUDIO").assertIsDisplayed()
    }

    @Test
    fun inicioSpheresBringASideSphereForwardAndOpenIt() = runComposeUiTest {
        showApp()
        val spheres = hasAnyAncestor(hasTestTag(HomeTestTags.Spheres))
        onNode(hasContentDescription("Academic") and spheres).performScrollTo()
        // A side sphere comes to the front first; only the front sphere opens.
        onNode(hasContentDescription("Personal") and spheres).performClick()
        onNode(hasContentDescription("Personal") and spheres).assertIsSelected().performClick()
        onNodeWithText("VIDA COTIDIANA").assertIsDisplayed()
    }

    @Test
    fun inicioToolSphereOpensItsTool() = runComposeUiTest {
        showApp()
        val spheres = hasAnyAncestor(hasTestTag(HomeTestTags.Spheres))
        // The wheel turns: the last tool waits above the first space.
        onNode(hasContentDescription("Progress") and spheres).performScrollTo().performClick()
        onNode(hasContentDescription("Progress") and spheres).assertIsSelected().performClick()
        onNodeWithText("SEGUIMIENTO").assertIsDisplayed()
    }

    private fun ComposeUiTest.tab(label: String) = inside(KiraTestTags.BottomBar, label)

    private fun ComposeUiTest.inside(tag: String, text: String) =
        onAllNodesWithText(text).filterToOne(hasAnyAncestor(hasTestTag(tag)))
}
