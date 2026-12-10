package app.kira.core.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.kira.core.data.db.KiraDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Migration safety net, driven by the schemas committed under core/data/schemas.
 *  - The committed schema of the current version must match the entities (Room checks the
 *    identity hash when it opens a database created from that JSON).
 *  - Data written with an old schema must still be there after every migration up to the
 *    current version. With only version 1 the chain is empty; each new version adds its
 *    Migration to KiraDatabase.MIGRATIONS and this test covers it automatically.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MigrationTest {
    private val dbName = "migration-test.db"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), KiraDatabase::class.java)

    @Test
    fun dataWrittenWithVersion1SurvivesUpToTheCurrentVersion() {
        helper.createDatabase(dbName, 1).apply {
            execSQL("INSERT INTO semesters (id, name, start_date, end_date, archived_at, created_at, updated_at) VALUES ('s1', '2027 Otoño', 20879, NULL, NULL, 1, 2)")
            execSQL("INSERT INTO subjects (id, semester_id, name, code, color, archived_at, created_at, updated_at) VALUES ('sub1', 's1', 'Álgebra', 'MAT101', 'Coral', NULL, 1, 1)")
            close()
        }
        for (version in 2..KiraDatabase.VERSION) {
            helper.runMigrationsAndValidate(dbName, version, true, *KiraDatabase.MIGRATIONS).close()
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.databaseBuilder(context, KiraDatabase::class.java, dbName)
            .addMigrations(*KiraDatabase.MIGRATIONS)
            .build()
        runBlocking {
            val semester = db.semesterDao().getById("s1")
            assertNotNull(semester)
            assertEquals("2027 Otoño", semester!!.name)
            assertEquals(1, db.semesterDao().countSubjects("s1"))
            assertEquals("Álgebra", db.subjectDao().getById("sub1")!!.name)
        }
        db.close()
        context.deleteDatabase(dbName)
    }
}
