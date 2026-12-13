package app.kira.android.presentation.academic

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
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
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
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
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.Subject
import app.kira.core.domain.usecase.SemesterDraft
import app.kira.core.domain.usecase.SubjectDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Academic (Phase 2B-2, stage 4) on the real navigation graph and a real Room database in memory:
 * on the JVM with Robolectric and on the iOS simulator.
 */
@OptIn(ExperimentalTestApi::class)
class AcademicTest : UiTest() {

    @Test
    fun createsASemesterAndASubject() = runComposeUiTest {
        val container = showAcademic()
        tap("Nuevo semestre")
        field("Nombre").performTextInput("2027 · Primer semestre")
        save()
        tap("2027 · Primer semestre")
        tap("Nueva asignatura")
        field("Nombre").performTextInput("Cálculo I")
        field("Código (opcional)").performTextInput("MAT101")
        save()
        waitForText("MAT101")
        // Editing keeps the subjects and changes the stored name.
        tap("Editar")
        field("Nombre").performTextReplacement("2027 · Semestre de otoño")
        save()
        waitForText("2027 · Semestre de otoño")
        val semester = runBlocking { container.observeSemesters().first().single() }
        assertEquals("2027 · Semestre de otoño", semester.name)
        val subject = runBlocking { container.observeSubjects(semester.id).first().single() }
        assertEquals("Cálculo I", subject.name)
        assertEquals("MAT101", subject.code)
    }

    @Test
    fun formsExplainWhatIsWrong() = runComposeUiTest {
        val container = showAcademic()
        seedSemester(container, "2026 · Segundo semestre")
        tap("Nuevo semestre")
        tap("Guardar")
        waitForText("Escribe un nombre.")
        field("Nombre").performTextInput("2026 · Segundo semestre")
        tap("Guardar")
        waitForText("Ya existe uno con este nombre.")
        assertEquals(1, runBlocking { container.observeSemesters().first().size })
    }

    @Test
    fun aSubjectMovesToAnotherSemester() = runComposeUiTest {
        val container = showAcademic()
        val from = seedSemester(container, "Otoño")
        val to = seedSemester(container, "Primavera")
        seedSubject(container, from, "Física")
        tap("Otoño")
        tap("Física")
        option("Primavera")
        save()
        waitUntil(timeoutMillis = 5_000) { runBlocking { container.observeSubjects(to.id).first().isNotEmpty() } }
        assertTrue(runBlocking { container.observeSubjects(from.id).first().isEmpty() })
    }

    @Test
    fun aSemesterWithSubjectsIsArchivedInsteadOfDeleted() = runComposeUiTest {
        val container = showAcademic()
        val semester = seedSemester(container, "Verano")
        seedSubject(container, semester, "Química")
        tap("Verano")
        tap("Eliminar")
        waitForText("Aún no se puede eliminar")
        inDialog("Archivar en su lugar").performClick()
        waitForText("Restaurar")
        assertNotNull(runBlocking { container.observeSemester(semester.id).first() }?.archivedAt)
        tap("Restaurar")
        waitForText("Archivar")
        assertEquals(null, runBlocking { container.observeSemester(semester.id).first() }?.archivedAt)
    }

    @Test
    fun anEmptySemesterAndASubjectAreDeletedAfterConfirming() = runComposeUiTest {
        val container = showAcademic()
        val semester = seedSemester(container, "Invierno")
        seedSubject(container, semester, "Biología")
        tap("Invierno")
        tap("Biología")
        tap("Eliminar")
        waitForText("¿Eliminar la asignatura?")
        inDialog("Eliminar").performClick()
        waitUntil(timeoutMillis = 5_000) { runBlocking { container.observeSubjects(semester.id, includeArchived = true).first().isEmpty() } }
        tap("Eliminar")
        waitForText("¿Eliminar el semestre?")
        inDialog("Eliminar").performClick()
        // The delete runs in the database first; then the screen goes back to the list.
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasTestTag(AcademicTestTags.List)).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag(AcademicTestTags.List).assertIsDisplayed()
        assertTrue(runBlocking { container.observeSemesters(includeArchived = true).first().isEmpty() })
    }

    // ------------------------------------------------------------ helpers

    private fun ComposeUiTest.showAcademic(): AppContainer {
        val (container, _) = testAppContainer()
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                KiraTheme(motion = KiraMotion(enabled = false)) { KiraApp() }
            }
        }
        onNodeWithContentDescription("Abrir menú de espacios y herramientas").performClick()
        onAllNodesWithText("Academic")
            .filterToOne(hasAnyAncestor(hasTestTag(KiraTestTags.Drawer)))
            .performClick()
        onNodeWithTag(AcademicTestTags.List).assertIsDisplayed()
        return container
    }

    private fun seedSemester(container: AppContainer, name: String): Semester = runBlocking {
        (container.saveSemester(SemesterDraft(name = name)) as SaveResult.Saved).value
    }

    private fun seedSubject(container: AppContainer, semester: Semester, name: String): Subject = runBlocking {
        (container.saveSubject(SubjectDraft(semesterId = semester.id, name = name)) as SaveResult.Saved).value
    }

    /** Waits for [text], scrolls to it (the test screen is short) and taps it. */
    private fun ComposeUiTest.tap(text: String) {
        waitForText(text)
        // Not a text field that still shows the same words while a form closes.
        onAllNodesWithText(text).filterToOne(!hasAnyAncestor(isDialog()) and !hasSetTextAction()).performScrollTo().performClick()
        waitForIdle()
    }

    /** A pill of an option selector, not a row with the same name. */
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

    private fun ComposeUiTest.inDialog(text: String): SemanticsNodeInteraction =
        onAllNodesWithText(text).filterToOne(hasAnyAncestor(isDialog()))

    private fun ComposeUiTest.field(label: String): SemanticsNodeInteraction {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodes(hasContentDescription(label) and hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        return onNode(hasContentDescription(label) and hasSetTextAction()).performScrollTo()
    }
}
