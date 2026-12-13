package app.kira.android.presentation.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.kira.android.UiTest
import app.kira.android.di.LocalAppContainer
import app.kira.android.di.testAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.model.WorkspaceKind
import app.kira.core.domain.usecase.ProjectDraft
import app.kira.core.domain.usecase.SemesterDraft
import app.kira.core.domain.usecase.SubjectDraft
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

/** Inicio's recent activity (Phase 2B-2, stage 6): real items that open where they live. */
@OptIn(ExperimentalTestApi::class)
class RecentActivityTest : UiTest() {

    @Test
    fun recentItemsAreRealAndOpenTheirForm() = runComposeUiTest {
        val (container, _) = testAppContainer()
        runBlocking {
            val semester = (container.saveSemester(SemesterDraft(name = "2027 · Primer semestre")) as SaveResult.Saved).value
            container.saveSubject(SubjectDraft(semesterId = semester.id, name = "Álgebra"))
            container.saveProject(ProjectDraft(workspaceId = WorkspaceKind.Projects.stableId, name = "Portafolio"))
        }
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
        tap("Álgebra")
        waitForText("Editar asignatura")
        onNodeWithContentDescription("Volver").performClick()
        tap("Portafolio")
        waitForText("Editar proyecto")
        onNodeWithContentDescription("Volver").performClick()
        tap("2027 · Primer semestre")
        waitForText("Nueva asignatura")
    }

    private fun ComposeUiTest.tap(text: String) {
        waitForText(text)
        onNodeWithText(text).performScrollTo().performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.waitForText(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }
}
