package app.kira.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path

/**
 * Preferences DataStore backed by Okio, available on every platform. The caller decides the
 * file: Android keeps files/datastore/kira_preferences.preferences_pb, iOS uses Application
 * Support (ADR-017). One instance per file and process.
 */
fun createPreferencesDataStore(
    path: Path,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { path })

/** File name shared by all platforms. */
const val PREFERENCES_FILE_NAME = "${DataStorePreferencesRepository.FILE_NAME}.preferences_pb"
