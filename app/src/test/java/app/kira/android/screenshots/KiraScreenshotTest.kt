package app.kira.android.screenshots

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.fixedClock
import app.kira.android.di.testAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.android.presentation.shell.KiraTestTags
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import app.kira.core.designsystem.component.KiraConfirmDialog
import app.kira.core.designsystem.component.KiraDatePickerDialog
import app.kira.core.designsystem.component.KiraDialogTone
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference screenshots of the Android UI before the Compose Multiplatform migration (Phase 2A-ter,
 * stage 0). They stay in :app during the whole phase, so every stage compares exactly the same
 * screens, pixel by pixel (verifyRoborazziDebug), against app/screenshots.
 *
 * Fixed setup: 411 × 891 dp at xxhdpi, API 35, Spanish, motion off, empty data and a fixed clock
 * (Friday 11 December 2026, 09:00 in America/Santiago).
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = PHONE)
class KiraScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val tmp = TemporaryFolder()

    private fun showApp() {
        val (container, _) = testAppContainer(
            context = ApplicationProvider.getApplicationContext<Context>(),
            preferencesDir = tmp.root,
            clock = fixedClock(Instant.parse("2026-12-11T12:00:00Z")),
            timeZone = TimeZone.of("America/Santiago"),
        )
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
        compose.waitForIdle()
    }

    private fun capture() {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage()
    }

    private fun tab(label: String) = inside(KiraTestTags.BottomBar, label)

    private fun inside(tag: String, text: String) =
        compose.onAllNodesWithText(text).filterToOne(hasAnyAncestor(hasTestTag(tag)))

    @Test
    fun inicioTop() {
        showApp()
        capture()
    }

    @Test
    fun inicioBottom() {
        showApp()
        // Scroll Inicio to its end with real swipes, as a person would.
        compose.onNodeWithTag(KiraTestTags.Home).performTouchInput { repeat(4) { swipeUp() } }
        capture()
    }

    @Test
    fun keep() {
        showApp()
        tab("Keep").performClick()
        capture()
    }

    @Test
    fun calendar() {
        showApp()
        tab("Calendar").performClick()
        capture()
    }

    @Test
    fun plan() {
        showApp()
        tab("Plan").performClick()
        capture()
    }

    @Test
    fun nucleo() {
        showApp()
        tab("Núcleo").performClick()
        capture()
    }

    @Test
    fun drawerOpen() {
        showApp()
        compose.onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        capture()
    }

    @Test
    fun workspaceAcademic() {
        showApp()
        compose.onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, "Academic").performClick()
        capture()
    }

    @Test
    fun toolFocus() {
        showApp()
        inside(KiraTestTags.Home, "Focus").performScrollTo().performClick()
        capture()
    }

    @Test
    @Config(qualifiers = TALL)
    fun designCatalog() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) { DesignCatalog() }
        }
        capture()
    }

    @Test
    fun formCatalog() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) { FormCatalog() }
        }
        capture()
    }

    @Test
    fun confirmDialog() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraConfirmDialog(
                    title = "¿Eliminar el semestre?",
                    message = "Esta acción no se puede deshacer. Se eliminarán 0 asignaturas.",
                    confirmLabel = "Eliminar",
                    dismissLabel = "Cancelar",
                    onConfirm = {},
                    onDismiss = {},
                    tone = KiraDialogTone.Danger,
                )
            }
        }
        compose.waitForIdle()
        // Dialogs live in their own window: capture the whole screen, not only the root.
        captureScreenRoboImage()
    }

    @Test
    fun confirmDialogNeutral() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraConfirmDialog(
                    title = "¿Archivar el semestre?",
                    message = "Dejará de aparecer en la lista. Podrás restaurarlo desde Archivados.",
                    confirmLabel = "Archivar",
                    dismissLabel = "Cancelar",
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage()
    }

    @Test
    fun datePickerDialog() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraDatePickerDialog(
                    // 2026-03-02T00:00:00Z. A past month, so Material's "today" ring (real clock) never
                    // appears in the image and the reference stays the same every day.
                    initialSelectedDateMillis = 1_772_409_600_000L,
                    confirmLabel = "Aceptar",
                    dismissLabel = "Cancelar",
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage()
    }

}

private const val PHONE = "es-w411dp-h891dp-xxhdpi"

/** The catalog does not fit on one phone screen, so it is captured on a taller one. */
private const val TALL = "es-w411dp-h1800dp-xxhdpi"
