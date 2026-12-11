package app.kira.core.data

import androidx.sqlite.SQLiteException
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.db.SemesterEntity
import app.kira.core.data.db.SubjectEntity
import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.model.WorkspaceKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Real storage on the iOS simulator: files in Library/Application Support (a fresh subfolder
 * per test, so the production files are never touched), the bundled SQLite driver and Room's
 * KSP-generated constructor for iosSimulatorArm64.
 */
class IosStorageTest {
    private lateinit var dir: Path

    @BeforeTest
    fun setUp() {
        dir = iosApplicationSupportDirectory() / "kira-test-${Random.nextLong().toULong()}"
        FileSystem.SYSTEM.createDirectories(dir)
    }

    @AfterTest
    fun tearDown() = FileSystem.SYSTEM.deleteRecursively(dir)

    @Test
    fun preferencesSurviveClosingAndReopeningInApplicationSupport() = runTest {
        assertTrue(dir.toString().contains("/Library/Application Support/"), "Unexpected location: $dir")

        val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val first = iosDataLayer(dir, firstScope)
        assertEquals(AnimationMode.System, first.preferences.observePreferences().first().animationMode)
        first.preferences.setAnimationMode(AnimationMode.Off)
        first.close()
        firstScope.coroutineContext[kotlinx.coroutines.Job]!!.cancelAndJoin()
        assertTrue(FileSystem.SYSTEM.exists(dir / "kira_preferences.preferences_pb"))

        val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val second = iosDataLayer(dir, secondScope)
        assertEquals(AnimationMode.Off, second.preferences.observePreferences().first().animationMode)
        second.close()
        secondScope.coroutineContext[kotlinx.coroutines.Job]!!.cancelAndJoin()
    }

    @Test
    fun aNewDatabaseHasTheFourWorkspacesInOrder() = runTest {
        val db = KiraDatabase.build(dir / KiraDatabase.FILE_NAME)
        try {
            val ids = db.workspaceDao().observeAll().first().map { it.id }
            assertEquals(WorkspaceKind.entries.map { it.stableId.value }, ids)
        } finally {
            db.close()
        }
        assertTrue(FileSystem.SYSTEM.exists(dir / "kira.db"))
    }

    @Test
    fun deletingASemesterWithSubjectsIsRefusedByTheDatabase() = runTest {
        val db = KiraDatabase.build(dir / KiraDatabase.FILE_NAME)
        try {
            db.semesterDao().upsert(SemesterEntity("s1", "2027 Otoño", null, null, null, 1, 1))
            db.subjectDao().upsert(SubjectEntity("sub1", "s1", "Física", null, "Sky", null, 1, 1))
            val error = assertFailsWith<SQLiteException> { db.semesterDao().deleteById("s1") }
            assertTrue(error.message.orEmpty().contains("FOREIGN KEY"), "Expected a FOREIGN KEY error, got: ${error.message}")
            assertNotNull(db.semesterDao().getById("s1"))
        } finally {
            db.close()
        }
    }

    @Test
    fun dataSurvivesClosingAndReopeningTheDatabase() = runTest {
        val path = dir / KiraDatabase.FILE_NAME
        val first = KiraDatabase.build(path)
        first.semesterDao().upsert(SemesterEntity("s1", "2027 Otoño", null, null, null, 1, 1))
        first.subjectDao().upsert(SubjectEntity("sub1", "s1", "Álgebra", "MAT101", "Coral", null, 1, 1))
        first.close()

        val reopened = KiraDatabase.build(path)
        try {
            assertEquals("2027 Otoño", reopened.semesterDao().getById("s1")?.name)
            assertEquals("Álgebra", reopened.subjectDao().getById("sub1")?.name)
            assertEquals(4, reopened.workspaceDao().observeAll().first().size)
        } finally {
            reopened.close()
        }
    }
}
