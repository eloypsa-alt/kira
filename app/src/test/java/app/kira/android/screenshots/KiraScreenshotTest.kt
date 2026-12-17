package app.kira.android.screenshots

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithTag
import app.kira.android.presentation.home.HomeTestTags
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
import androidx.compose.ui.test.onFirst
import app.kira.android.di.AppContainer
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.usecase.ProjectDraft
import app.kira.core.domain.usecase.SemesterDraft
import app.kira.core.domain.usecase.SubjectDraft
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import app.kira.core.domain.model.WorkspaceKind as DomainWorkspace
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

    private fun showApp(seed: suspend (AppContainer) -> Unit = {}) {
        val (container, _) = testAppContainer(
            context = ApplicationProvider.getApplicationContext<Context>(),
            preferencesDir = tmp.root,
            clock = fixedClock(Instant.parse("2026-12-11T12:00:00Z")),
            timeZone = TimeZone.of("America/Santiago"),
        )
        runBlocking { seed(container) }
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
        // Phase 2C: Inicio got shorter and four swipes could stop mid-fling, so the image changed
        // between runs. Scrolling to the closing line always lands on the same position.
        // The recent-activity empty state appears only once the database answers; before that the
        // page is shorter and the scroll lands elsewhere, so wait for it first.
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText("Nada reciente todavía").fetchSemanticsNodes().isNotEmpty()
        }
        inside(KiraTestTags.Home, "Everything has a place.").performScrollTo()
        compose.waitForIdle()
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

    // ------------------------------------------------------------ Phase 2B-2: screens with data

    private suspend fun seedStudies(container: AppContainer) {
        val semester = (container.saveSemester(
            SemesterDraft(name = "2027 · Primer semestre", startDate = LocalDate(2027, 3, 1), endDate = LocalDate(2027, 7, 16)),
        ) as SaveResult.Saved).value
        container.saveSubject(SubjectDraft(semesterId = semester.id, name = "Cálculo I", code = "MAT101", color = ColorTag.Yellow))
        container.saveSubject(SubjectDraft(semesterId = semester.id, name = "Física general", code = "FIS100", color = ColorTag.Sky))
        container.saveSubject(SubjectDraft(semesterId = semester.id, name = "Taller de escritura", color = ColorTag.Lilac))
        container.saveSemester(SemesterDraft(name = "2026 · Segundo semestre", startDate = LocalDate(2026, 8, 3), endDate = LocalDate(2026, 12, 18)))
    }

    private fun openSpace(name: String) {
        compose.onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, name).performClick()
        compose.waitForIdle()
    }

    private fun tapText(text: String) {
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodesWithText(text).onFirst().performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun academicWithSemesters() {
        showApp(::seedStudies)
        openSpace("Academic")
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText("2027 · Primer semestre").fetchSemanticsNodes().isNotEmpty() }
        capture()
    }

    @Test
    fun semesterDetail() {
        showApp(::seedStudies)
        openSpace("Academic")
        tapText("2027 · Primer semestre")
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText("Cálculo I").fetchSemanticsNodes().isNotEmpty() }
        capture()
    }

    @Test
    @Config(qualifiers = TALL)
    fun subjectForm() {
        showApp(::seedStudies)
        openSpace("Academic")
        tapText("2027 · Primer semestre")
        tapText("Física general")
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText("Editar asignatura").fetchSemanticsNodes().isNotEmpty() }
        capture()
    }

    @Test
    fun projectsWithData() {
        showApp { c ->
            val space = DomainWorkspace.Projects.stableId
            c.saveProject(ProjectDraft(workspaceId = space, name = "Portafolio", status = ProjectStatus.Active, color = ColorTag.Coral, dueDate = LocalDate(2027, 1, 15)))
            c.saveProject(ProjectDraft(workspaceId = space, name = "Tesis", status = ProjectStatus.Paused, color = ColorTag.Sage))
            c.saveProject(ProjectDraft(workspaceId = space, name = "Web del club", status = ProjectStatus.Done, color = ColorTag.Amber))
        }
        openSpace("Projects")
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText("Portafolio").fetchSemanticsNodes().isNotEmpty() }
        capture()
    }

    @Test
    fun inicioRecentActivity() {
        showApp(::seedStudies)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodesWithText("Cálculo I").fetchSemanticsNodes().isNotEmpty() }
        // Scroll to the node instead of swiping: a swipe's fling did not always stop at the same place.
        compose.onNodeWithText("Cálculo I").performScrollTo()
        capture()
    }

    @Test
    fun inicioSpheres() {
        showApp()
        // The author's sphere selector (decision V6), with its group title, spheres, name and description.
        compose.onNodeWithTag(HomeTestTags.Spheres).performScrollTo()
        capture()
    }

    @Test
    fun toolFocus() {
        showApp()
        compose.onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        inside(KiraTestTags.Drawer, "Focus").performScrollTo().performClick()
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
    fun organicCatalog() {
        compose.setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) { OrganicCatalog() }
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
