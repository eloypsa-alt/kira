package app.kira.android.presentation.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.kira.android.UiTest
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.testAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.android.presentation.shell.KiraTestTags
import app.kira.android.presentation.shell.animationsEnabled
import app.kira.android.presentation.shell.rememberKiraMotion
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.model.AnimationMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Ajustes (Phase 2B, decision E3), on the JVM with Robolectric and on the iOS simulator. */
@OptIn(ExperimentalTestApi::class)
class SettingsTest : UiTest() {

    @Test
    fun theUsersChoiceWinsOverTheSystem() {
        assertTrue(animationsEnabled(AnimationMode.System, systemEnabled = true))
        assertFalse(animationsEnabled(AnimationMode.System, systemEnabled = false))
        assertTrue(animationsEnabled(AnimationMode.On, systemEnabled = false))
        assertFalse(animationsEnabled(AnimationMode.Off, systemEnabled = true))
    }

    @Test
    fun drawerOpensSettings() = runComposeUiTest {
        val (container, _) = testAppContainer()
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
        onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        onAllNodesWithText("Ajustes")
            .filterToOne(hasAnyAncestor(hasTestTag(KiraTestTags.Drawer)))
            .performScrollTo()
            .performClick()
        waitForIdle()
        onNodeWithTag(SettingsTestTags.Screen).assertExists()
        onNodeWithContentDescription("Volver").assertIsDisplayed()
    }

    @Test
    fun theChoiceIsStoredAndTheAppFollowsIt() = runComposeUiTest {
        val (container, data) = testAppContainer()
        var motionEnabled: Boolean? = null
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                val motion = rememberKiraMotion()
                motionEnabled = motion.enabled
                // The screen itself is drawn without motion so the test never waits on an animation.
                KiraTheme(motion = KiraMotion(enabled = false)) { SettingsRoute() }
            }
        }
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText("Seguir el sistema").fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("Seguir el sistema").assertIsSelected()

        onNodeWithText("Siempre desactivadas").performScrollTo().assertIsNotSelected().performClick()
        // The selection only changes once DataStore has stored it and the flow has answered.
        waitUntil(timeoutMillis = 10_000) {
            onAllNodes(hasText("Siempre desactivadas") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        assertEquals(false, motionEnabled)
        assertEquals(
            AnimationMode.Off,
            runBlocking { data.preferences.observePreferences().first().animationMode },
        )

        onNodeWithText("Siempre activas").performScrollTo().performClick()
        // Wait on the semantics tree, which lets composition run between checks; a plain variable
        // check alone does not, so the app-wide value would never be refreshed.
        waitUntil(timeoutMillis = 10_000) {
            onAllNodes(hasText("Siempre activas") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
        assertEquals(true, motionEnabled)
        assertEquals(
            AnimationMode.On,
            runBlocking { data.preferences.observePreferences().first().animationMode },
        )
    }

    @Test
    fun settingsShowsTheStoredChoice() = runComposeUiTest {
        val (container, data) = testAppContainer()
        runBlocking { data.preferences.setAnimationMode(AnimationMode.On) }
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = rememberKiraMotion()) { SettingsRoute() }
            }
        }
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText("Siempre activas").fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("Siempre activas").assertIsSelected()
        onNodeWithText("Seguir el sistema").assertIsNotSelected()
    }
}
