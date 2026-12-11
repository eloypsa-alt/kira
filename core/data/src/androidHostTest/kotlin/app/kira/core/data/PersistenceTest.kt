package app.kira.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.db.build
import app.kira.core.data.repository.RoomProjectRepository
import app.kira.core.data.repository.RoomSemesterRepository
import app.kira.core.data.repository.RoomSubjectRepository
import app.kira.core.data.repository.RoomWorkspaceRepository
import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.WorkspaceKind
import app.kira.core.domain.usecase.ProjectDraft
import app.kira.core.domain.usecase.SaveProjectUseCase
import app.kira.core.domain.usecase.SaveSemesterUseCase
import app.kira.core.domain.usecase.SaveSubjectUseCase
import app.kira.core.domain.usecase.SemesterDraft
import app.kira.core.domain.usecase.SubjectDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Real persistence: data written through the production use cases and repositories into a
 * database FILE is still there after the database is closed and opened again (spec 19).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class PersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "persistence-test.db"
    private val clock = object : Clock {
        override fun now() = Instant.parse("2026-12-10T12:00:00Z")
    }

    @Before
    fun clean() { context.deleteDatabase(name) }

    @After
    fun cleanUp() { context.deleteDatabase(name) }

    @Test
    fun dataSurvivesClosingAndReopeningTheDatabase() = runTest {
        val first = KiraDatabase.build(context, name)
        val semesters = RoomSemesterRepository(first.semesterDao())
        val subjects = RoomSubjectRepository(first.subjectDao())
        val projects = RoomProjectRepository(first.projectDao())
        val workspaces = RoomWorkspaceRepository(first.workspaceDao())

        val semester = (SaveSemesterUseCase(semesters, clock, IdGenerator.Uuid)(
            SemesterDraft(name = "2027 Otoño", startDate = LocalDate(2027, 3, 1), endDate = LocalDate(2027, 7, 15)),
        ) as SaveResult.Saved).value
        val subject = (SaveSubjectUseCase(subjects, semesters, clock, IdGenerator.Uuid)(
            SubjectDraft(semesterId = semester.id, name = "Álgebra", code = "MAT101", color = ColorTag.Coral),
        ) as SaveResult.Saved).value
        val project = (SaveProjectUseCase(projects, workspaces, clock, IdGenerator.Uuid)(
            ProjectDraft(workspaceId = WorkspaceKind.Projects.stableId, name = "Tesis", description = "Capítulo 1",
                status = ProjectStatus.Paused, color = ColorTag.Sage, dueDate = LocalDate(2027, 11, 30)),
        ) as SaveResult.Saved).value
        first.close()

        val reopened = KiraDatabase.build(context, name)
        assertEquals(semester, RoomSemesterRepository(reopened.semesterDao()).get(semester.id))
        assertEquals(subject, RoomSubjectRepository(reopened.subjectDao()).get(subject.id))
        assertEquals(project, RoomProjectRepository(reopened.projectDao()).get(project.id))
        // The seed is idempotent: reopening never duplicates the four workspaces.
        assertEquals(4, RoomWorkspaceRepository(reopened.workspaceDao()).observeWorkspaces().first().size)

        // Duplicate detection folds accents' case too ("álgebra" == "Álgebra").
        val dup = SaveSubjectUseCase(RoomSubjectRepository(reopened.subjectDao()), RoomSemesterRepository(reopened.semesterDao()), clock, IdGenerator.Uuid)(
            SubjectDraft(semesterId = semester.id, name = "ÁLGEBRA"),
        )
        assertEquals(setOf(ValidationError.DuplicateName), (dup as SaveResult.Invalid).errors)
        reopened.close()
    }
}
