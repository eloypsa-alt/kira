package app.kira.core.data

import android.content.Context
import android.database.SQLException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.db.build
import app.kira.core.data.db.ProjectEntity
import app.kira.core.data.db.SemesterEntity
import app.kira.core.data.db.SubjectEntity
import app.kira.core.data.repository.RoomRecentActivityRepository
import app.kira.core.data.repository.RoomWorkspaceRepository
import app.kira.core.domain.model.RecentItemType
import app.kira.core.domain.model.WorkspaceKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Schema-level guarantees: seed data, foreign keys and the recent-activity query. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class KiraDatabaseTest {
    private lateinit var db: KiraDatabase

    @Before
    fun setUp() {
        db = KiraDatabase.build(ApplicationProvider.getApplicationContext<Context>(), name = null)
    }

    @After
    fun tearDown() = db.close()

    /**
     * The block must fail on a foreign key. Through the SQLite driver API the error surfaces
     * as android.database.SQLException (androidx.sqlite's SQLiteException on Android), not
     * always as the framework's SQLiteConstraintException, so the check is on the message.
     */
    private fun assertForeignKeyViolation(block: () -> Unit) {
        val error = assertThrows(SQLException::class.java) { block() }
        assertTrue("Expected a FOREIGN KEY error, got: ${error.message}", error.message.orEmpty().contains("FOREIGN KEY"))
    }

    private fun semester(id: String, updated: Long = 1) = SemesterEntity(id, "S-$id", null, null, null, 1, updated)

    @Test
    fun fourFixedWorkspacesExistInOrder() = runTest {
        val workspaces = RoomWorkspaceRepository(db.workspaceDao()).observeWorkspaces().first()
        assertEquals(WorkspaceKind.entries, workspaces.map { it.kind })
        assertEquals(WorkspaceKind.entries.map { it.stableId }, workspaces.map { it.id })
    }

    @Test
    fun deletingASemesterWithSubjectsIsRefusedByTheDatabase() = runTest {
        db.semesterDao().upsert(semester("s1"))
        db.subjectDao().upsert(SubjectEntity("sub1", "s1", "Física", null, "Sky", null, 1, 1))
        assertForeignKeyViolation {
            kotlinx.coroutines.runBlocking { db.semesterDao().deleteById("s1") }
        }
        assertEquals(1, db.semesterDao().countSubjects("s1"))
        assertEquals(1, db.subjectDao().deleteById("sub1"))
        assertEquals(1, db.semesterDao().deleteById("s1"))
    }

    @Test
    fun aSubjectCannotPointToAMissingSemester() {
        assertForeignKeyViolation {
            kotlinx.coroutines.runBlocking {
                db.subjectDao().upsert(SubjectEntity("sub1", "missing", "Física", null, "Sky", null, 1, 1))
            }
        }
    }

    @Test
    fun aProjectCannotPointToAMissingWorkspace() {
        assertForeignKeyViolation {
            kotlinx.coroutines.runBlocking {
                db.projectDao().upsert(ProjectEntity("p1", "workspace-x", "Tesis", "", "Active", "Yellow", null, null, 1, 1))
            }
        }
    }

    @Test
    fun recentActivityMergesTablesNewestFirstAndSkipsArchived() = runTest {
        db.semesterDao().upsert(semester("s1", updated = 10))
        db.subjectDao().upsert(SubjectEntity("sub1", "s1", "Física", null, "Sky", null, 1, 30))
        db.projectDao().upsert(ProjectEntity("p1", WorkspaceKind.Projects.stableId.value, "Tesis", "", "Active", "Yellow", null, null, 20, 20))
        db.projectDao().upsert(ProjectEntity("p2", WorkspaceKind.Ideas.stableId.value, "Vieja", "", "Done", "Sage", null, 99, 1, 40))

        val recent = RoomRecentActivityRepository(db.recentActivityDao()).observeRecent(10).first()
        assertEquals(listOf("sub1", "p1", "s1"), recent.map { it.id })
        assertEquals(listOf(RecentItemType.Subject, RecentItemType.Project, RecentItemType.Semester), recent.map { it.type })
        assertTrue(recent[0].wasEdited)
        assertFalse(recent[1].wasEdited)

        val limited = RoomRecentActivityRepository(db.recentActivityDao()).observeRecent(2).first()
        assertEquals(2, limited.size)
    }
}
