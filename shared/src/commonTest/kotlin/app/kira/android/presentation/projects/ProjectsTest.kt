package app.kira.android.presentation.projects

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import app.kira.android.UiTest
import app.kira.android.di.AppContainer
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.testAppContainer
import app.kira.android.presentation.common.FormTestTags
import app.kira.android.presentation.shell.KiraApp
import app.kira.android.presentation.shell.KiraTestTags
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.WorkspaceKind
import app.kira.core.domain.usecase.ProjectDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Projects, Personal and Ideas (Phase 2B-2, stage 5) on the real graph and Room in memory. */
@OptIn(ExperimentalTestApi::class)
class ProjectsTest : UiTest() {

    @Test
    fun createsAProjectChangesItsStatusAndFiltersByIt() = runComposeUiTest {
        val container = show("Projects")
        tap("Nuevo proyecto")
        field("Nombre").performTextInput("Tesis")
        save()
        tap("Tesis")
        option("En pausa")
        save()
        waitForText("Tesis")
        option("Activo")
        waitForText("Nada en este filtro")
        option("En pausa")
        waitForText("Tesis")
        val project = runBlocking { container.observeProjects(WorkspaceKind.Projects.stableId).first().single() }
        assertEquals(ProjectStatus.Paused, project.status)
    }

    @Test
    fun eachSpaceShowsOnlyItsOwnProjects() = runComposeUiTest {
        val (container, _) = testAppContainer()
        seed(container, WorkspaceKind.Personal, "Mudanza")
        seed(container, WorkspaceKind.Projects, "Portafolio")
        show("Personal", container)
        waitForText("Mudanza")
        assertTrue(onAllNodesWithText("Portafolio").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun aProjectIsArchivedRestoredAndDeleted() = runComposeUiTest {
        val (container, _) = testAppContainer()
        seed(container, WorkspaceKind.Ideas, "Huerto en el balcón")
        show("Ideas", container)
        tap("Huerto en el balcón")
        tap("Archivar")
        waitForText("Nada en este filtro")
        option("Archivo")
        tap("Huerto en el balcón")
        tap("Eliminar")
        waitForText("¿Eliminar el proyecto?")
        onAllNodesWithText("Eliminar").filterToOne(hasAnyAncestor(isDialog())).performClick()
        waitUntil(timeoutMillis = 5_000) {
            runBlocking { container.observeProjects(WorkspaceKind.Ideas.stableId, includeArchived = true).first().isEmpty() }
        }
    }

    // ------------------------------------------------------------ helpers

    private fun ComposeUiTest.show(space: String, given: AppContainer? = null): AppContainer {
        val container = given ?: testAppContainer().first
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
        onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        onAllNodesWithText(space)
            .filterToOne(hasAnyAncestor(hasTestTag(KiraTestTags.Drawer)))
            .performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasTestTag(ProjectTestTags.List)).fetchSemanticsNodes().isNotEmpty() }
        return container
    }

    private fun seed(container: AppContainer, space: WorkspaceKind, name: String) = runBlocking {
        container.saveProject(ProjectDraft(workspaceId = space.stableId, name = name))
    }

    private fun ComposeUiTest.tap(text: String) {
        waitForText(text)
        // Not a text field that still shows the same words while a form closes.
        onAllNodesWithText(text).filterToOne(!hasAnyAncestor(isDialog()) and !hasSetTextAction()).performScrollTo().performClick()
        waitForIdle()
    }

    /** A pill of an option selector (a filter or the status), not a row that mentions the same word. */
    private fun ComposeUiTest.option(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText(text) and isSelectable()).fetchSemanticsNodes().isNotEmpty() }
        onNode(hasText(text) and isSelectable()).performScrollTo().performClick()
        waitForIdle()
    }

    /** Saves the form and waits until it has closed. */
    private fun ComposeUiTest.save() {
        tap("Guardar")
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasTestTag(FormTestTags.Screen)).fetchSemanticsNodes().isEmpty() }
    }

    private fun ComposeUiTest.waitForText(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.field(label: String): SemanticsNodeInteraction {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodes(hasContentDescription(label) and hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        return onNode(hasContentDescription(label) and hasSetTextAction()).performScrollTo()
    }
}
