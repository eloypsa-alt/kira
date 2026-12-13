package app.kira.core.designsystem

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.kira.core.designsystem.component.KiraButton
import app.kira.core.designsystem.component.KiraListRow
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Runs the same Compose UI tests on Android (Robolectric) and on the iOS simulator. */
@OptIn(ExperimentalTestApi::class)
class DesignSystemUiTest : UiTest() {

    @Test
    fun themeSetsManropeInEveryWeight() = runComposeUiTest {
        var families = emptyList<FontFamily?>()
        var weights = emptyList<FontWeight?>()
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                val type = KiraTheme.typography
                val styles = listOf(type.display, type.headline, type.title, type.subtitle, type.body, type.bodySmall, type.label, type.micro)
                families = styles.map { it.fontFamily }
                weights = styles.map { it.fontWeight }
                BasicText("Keep. Guarda. Anote.", Modifier.testTag("sample"), style = type.body)
            }
        }
        onNodeWithTag("sample").assertTextEquals("Keep. Guarda. Anote.")
        // One family for the whole scale, and it is the bundled font, not the platform default.
        assertEquals(1, families.toSet().size)
        assertNotEquals<FontFamily?>(FontFamily.Default, families.first())
        assertTrue(families.first() != null)
        assertEquals(
            setOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold),
            weights.filterNotNull().toSet(),
        )
    }

    @Test
    fun componentsRenderAndReactInsideTheTheme() = runComposeUiTest {
        var clicks = 0
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                androidx.compose.foundation.layout.Column {
                    KiraButton("Guardar", onClick = { clicks++ })
                    KiraListRow("Academic", KiraGlyph.Academic, onClick = {}, caption = "Espacio")
                }
            }
        }
        onNodeWithText("Academic").assertIsDisplayed()
        onNodeWithText("Guardar").assertIsDisplayed().performClick()
        waitForIdle()
        assertEquals(1, clicks)
    }
}
