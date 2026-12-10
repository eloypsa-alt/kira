package app.kira.core.domain.usecase

import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.fake.FakeSemesterRepository
import app.kira.core.domain.fake.FakeSubjectRepository
import app.kira.core.domain.fake.MutableClock
import app.kira.core.domain.fake.SequentialIds
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

class SemesterUseCasesTest {
    private val clock = MutableClock()
    private val subjects = FakeSubjectRepository()
    private val repo = FakeSemesterRepository(subjects)
    private val save = SaveSemesterUseCase(repo, clock, SequentialIds())

    private fun SaveResult<Semester>.saved() = (this as SaveResult.Saved).value

    @Test
    fun `creates a semester with normalised name and timestamps`() = runTest {
        val s = save(SemesterDraft(name = "  2027   Otoño ", startDate = LocalDate(2027, 3, 1))).saved()
        assertEquals("2027 Otoño", s.name)
        assertEquals(SemesterId("id-1"), s.id)
        assertEquals(clock.now, s.createdAt)
        assertEquals(s.createdAt, s.updatedAt)
        assertEquals(s, repo.get(s.id))
    }

    @Test
    fun `rejects empty name, long name and inverted dates`() = runTest {
        val r = save(SemesterDraft(name = "   ", startDate = LocalDate(2027, 7, 1), endDate = LocalDate(2027, 3, 1)))
        assertEquals(setOf(ValidationError.NameRequired, ValidationError.EndBeforeStart), (r as SaveResult.Invalid).errors)
        val long = save(SemesterDraft(name = "x".repeat(81)))
        assertEquals(setOf(ValidationError.NameTooLong), (long as SaveResult.Invalid).errors)
        assertTrue(repo.items.value.isEmpty())
    }

    @Test
    fun `rejects duplicate names ignoring case but allows renaming itself`() = runTest {
        val first = save(SemesterDraft(name = "Semestre 1")).saved()
        val dup = save(SemesterDraft(name = "semestre 1"))
        assertEquals(setOf(ValidationError.DuplicateName), (dup as SaveResult.Invalid).errors)
        val same = save(SemesterDraft(id = first.id, name = "SEMESTRE 1"))
        assertTrue(same is SaveResult.Saved)
    }

    @Test
    fun `editing keeps createdAt and moves updatedAt`() = runTest {
        val s = save(SemesterDraft(name = "A")).saved()
        clock.now = Instant.parse("2026-12-11T08:00:00Z")
        val edited = save(SemesterDraft(id = s.id, name = "B")).saved()
        assertEquals(s.createdAt, edited.createdAt)
        assertEquals(clock.now, edited.updatedAt)
    }

    @Test
    fun `editing a deleted semester reports not found`() = runTest {
        assertEquals(SaveResult.NotFound, save(SemesterDraft(id = SemesterId("missing"), name = "X")))
    }

    @Test
    fun `archive hides from the default list and restore brings it back`() = runTest {
        val s = save(SemesterDraft(name = "A")).saved()
        val archive = SetSemesterArchivedUseCase(repo, clock)
        val observe = ObserveSemestersUseCase(repo)
        assertTrue(archive(s.id, true))
        assertTrue(observe().first().isEmpty())
        assertEquals(1, observe(includeArchived = true).first().size)
        assertTrue(archive(s.id, false))
        assertNull(repo.get(s.id)!!.archivedAt)
    }

    @Test
    fun `delete is blocked while the semester has subjects`() = runTest {
        val s = save(SemesterDraft(name = "A")).saved()
        SaveSubjectUseCase(subjects, repo, clock, SequentialIds()).invoke(SubjectDraft(semesterId = s.id, name = "Cálculo"))
        val delete = DeleteSemesterUseCase(repo)
        assertEquals(DeleteResult.BlockedByChildren(1), delete(s.id))
        assertEquals(s, repo.get(s.id))
        subjects.items.value = emptyMap()
        assertEquals(DeleteResult.Deleted, delete(s.id))
        assertEquals(DeleteResult.NotFound, delete(s.id))
    }
}
