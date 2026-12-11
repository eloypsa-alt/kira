package app.kira.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.kira.core.data.preferences.DataStorePreferencesRepository
import app.kira.core.domain.model.AnimationMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Preferences survive a new DataStore instance on the same file, i.e. an app restart. */
class PreferencesPersistenceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun animationModeDefaultsToSystemAndPersists() = runBlocking {
        val file = tmp.newFile("kira_preferences.preferences_pb").also { it.delete() }

        val job1 = SupervisorJob()
        val first = DataStorePreferencesRepository(
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job1)) { file },
        )
        assertEquals(AnimationMode.System, first.observePreferences().first().animationMode)
        first.setAnimationMode(AnimationMode.Off)
        assertEquals(AnimationMode.Off, first.observePreferences().first().animationMode)
        job1.cancelAndJoin()

        val job2 = SupervisorJob()
        val second = DataStorePreferencesRepository(
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job2)) { file },
        )
        assertEquals(AnimationMode.Off, second.observePreferences().first().animationMode)
        job2.cancelAndJoin()
    }
}
