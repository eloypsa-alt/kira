package app.kira.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.core.data.preferences.DataStorePreferencesRepository
import app.kira.core.domain.model.AnimationMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

/**
 * 2A-bis must not move existing Android data. The production factory still writes the
 * database to getDatabasePath("kira.db") and the preferences to
 * files/datastore/kira_preferences.preferences_pb, the paths used since phase 2A.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AndroidStoragePathsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun productionStorageKeepsThePhase2aPaths() = runBlocking<Unit> {
        val expectedDb = context.getDatabasePath("kira.db")
        val expectedPrefs = File(context.filesDir, "datastore/kira_preferences.preferences_pb")
        assertEquals(expectedPrefs.absolutePath, androidPreferencesFile(context).absolutePath)

        val data = KiraDataLayer.create(context)
        try {
            assertEquals(4, data.workspaces.observeWorkspaces().first().size)
            data.preferences.setAnimationMode(AnimationMode.On)
            assertEquals(AnimationMode.On, data.preferences.observePreferences().first().animationMode)
        } finally {
            data.close()
        }
        assertTrue("Database not at ${expectedDb.absolutePath}", expectedDb.exists())
        assertTrue("Preferences not at ${expectedPrefs.absolutePath}", expectedPrefs.exists())
        assertEquals("kira_preferences", DataStorePreferencesRepository.FILE_NAME)
    }
}
