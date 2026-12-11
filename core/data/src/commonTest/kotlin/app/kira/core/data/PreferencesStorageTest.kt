package app.kira.core.data

import app.kira.core.data.preferences.DataStorePreferencesRepository
import app.kira.core.data.preferences.PREFERENCES_FILE_NAME
import app.kira.core.data.preferences.createPreferencesDataStore
import app.kira.core.domain.model.AnimationMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Shared on Android (host test) and iOS (simulator): the common Okio-based DataStore writes a
 * real file, and a second instance on the same file, as after an app restart, reads it back.
 */
class PreferencesStorageTest {
    @Test
    fun preferencesWrittenThroughTheSharedStoreSurviveANewInstance() = runTest {
        val dir = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "kira-prefs-${Random.nextLong().toULong()}"
        val file = dir / PREFERENCES_FILE_NAME
        try {
            withContext(Dispatchers.IO) {
                val firstJob = SupervisorJob()
                val first = DataStorePreferencesRepository(
                    createPreferencesDataStore(file, CoroutineScope(Dispatchers.IO + firstJob)),
                )
                assertEquals(AnimationMode.System, first.observePreferences().first().animationMode)
                first.setAnimationMode(AnimationMode.Off)
                firstJob.cancelAndJoin()
                assertTrue(FileSystem.SYSTEM.exists(file), "Preferences file was not written at $file")

                val secondJob = SupervisorJob()
                val second = DataStorePreferencesRepository(
                    createPreferencesDataStore(file, CoroutineScope(Dispatchers.IO + secondJob)),
                )
                assertEquals(AnimationMode.Off, second.observePreferences().first().animationMode)
                secondJob.cancelAndJoin()
            }
        } finally {
            FileSystem.SYSTEM.deleteRecursively(dir)
        }
    }
}
