package app.kira.android.presentation.shell

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.core.app.ApplicationProvider
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.testAppContainer
import org.junit.rules.TemporaryFolder
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Exercises the real navigation graph on the JVM with Robolectric. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class KiraAppNavigationTest {

    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    @Before
    fun setUp() {
        val (container, _) = testAppContainer(ApplicationProvider.getApplicationContext<Context>(), tmp.root)
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
    }

    @Test
    fun startsOnInicio() {
        tab("Inicio").assertIsSelected()
        compose.onNodeWithText("SOMETHING NEW?").assertIsDisplayed()
    }

    @Test
    fun bottomBarSwitchesTabs() {
        tab("Keep").performClick()
        compose.onNodeWithText("NOTAS · EDITOR").assertIsDisplayed()
        tab("Keep").assertIsSelected()

        tab("Núcleo").performClick()
        compose.onNodeWithText("ARCHIVOS · SEMESTRES").assertIsDisplayed()
    }

    @Test
    fun drawerOpensWorkspaceAndBackReturns() {
        compose.onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, "Academic").performClick()
        compose.onNodeWithText("ESTUDIO").assertIsDisplayed()

        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("SOMETHING NEW?").assertIsDisplayed()
    }

    @Test
    fun inicioQuickAccessOpensTool() {
        inside(KiraTestTags.Home, "Focus").performScrollTo().performClick()
        compose.onNodeWithText("CONCENTRACIÓN").assertIsDisplayed()
    }

    private fun tab(label: String) = inside(KiraTestTags.BottomBar, label)

    private fun inside(tag: String, text: String) =
        compose.onAllNodesWithText(text).filterToOne(hasAnyAncestor(hasTestTag(tag)))
}
