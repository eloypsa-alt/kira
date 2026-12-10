package app.kira.core.domain.usecase

import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.fake.FakeProjectRepository
import app.kira.core.domain.fake.FakeSemesterRepository
import app.kira.core.domain.fake.FakeSubjectRepository
import app.kira.core.domain.fake.FakeWorkspaceRepository
import app.kira.core.domain.fake.MutableClock
import app.kira.core.domain.fake.SequentialIds
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.model.WorkspaceKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubjectAndProjectUseCasesTest {
    private val clock = MutableClock()
    private val ids = SequentialIds()
    private val subjects = FakeSubjectRepository()
    private val semesters = FakeSemesterRepository(subjects)
    private val projects = FakeProjectRepository()

    @Test
    fun `subject needs an existing semester and a unique name within it`() = runTest {
        val save = SaveSubjectUseCase(subjects, semesters, clock, ids)
        val orphan = save(SubjectDraft(semesterId = SemesterId("missing"), name = "Física"))
        assertEquals(setOf(ValidationError.ParentNotFound), (orphan as SaveResult.Invalid).errors)

        val s1 = (SaveSemesterUseCase(semesters, clock, ids)(SemesterDraft(name = "S1")) as SaveResult.Saved).value
        val s2 = (SaveSemesterUseCase(semesters, clock, ids)(SemesterDraft(name = "S2")) as SaveResult.Saved).value
        val ok = save(SubjectDraft(semesterId = s1.id, name = "Física", code = "  FIS101 ", color = ColorTag.Sky))
        val subject = (ok as SaveResult.Saved).value
        assertEquals("FIS101", subject.code)
        assertEquals(ColorTag.Sky, subject.color)

        val dup = save(SubjectDraft(semesterId = s1.id, name = "física"))
        assertEquals(setOf(ValidationError.DuplicateName), (dup as SaveResult.Invalid).errors)
        assertTrue(save(SubjectDraft(semesterId = s2.id, name = "Física")) is SaveResult.Saved)

        val blankCode = save(SubjectDraft(id = subject.id, semesterId = s1.id, name = "Física", code = "  "))
        assertNull((blankCode as SaveResult.Saved).value.code)
        assertEquals(DeleteResult.Deleted, DeleteSubjectUseCase(subjects)(subject.id))
    }

    @Test
    fun `project belongs to an existing workspace and can be filtered by it`() = runTest {
        val save = SaveProjectUseCase(projects, FakeWorkspaceRepository(), clock, ids)
        val bad = save(ProjectDraft(workspaceId = WorkspaceId("nope"), name = "Tesis"))
        assertEquals(setOf(ValidationError.ParentNotFound), (bad as SaveResult.Invalid).errors)

        val p = (save(ProjectDraft(workspaceId = WorkspaceKind.Projects.stableId, name = "Tesis", status = ProjectStatus.Paused)) as SaveResult.Saved).value
        save(ProjectDraft(workspaceId = WorkspaceKind.Personal.stableId, name = "Mudanza"))
        val observe = ObserveProjectsUseCase(projects)
        assertEquals(listOf(p), observe(WorkspaceKind.Projects.stableId).first())
        assertEquals(2, observe().first().size)

        val tooLong = save(ProjectDraft(workspaceId = WorkspaceKind.Projects.stableId, name = "Otro", description = "x".repeat(2001)))
        assertEquals(setOf(ValidationError.DescriptionTooLong), (tooLong as SaveResult.Invalid).errors)

        assertTrue(SetProjectArchivedUseCase(projects, clock)(p.id, true))
        assertEquals(1, observe().first().size)
        assertEquals(DeleteResult.Deleted, DeleteProjectUseCase(projects)(p.id))
        assertEquals(DeleteResult.NotFound, DeleteProjectUseCase(projects)(p.id))
    }
}
