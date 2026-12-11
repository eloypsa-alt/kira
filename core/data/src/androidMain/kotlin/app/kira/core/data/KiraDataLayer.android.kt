package app.kira.core.data

import android.content.Context
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.db.build
import app.kira.core.data.preferences.PREFERENCES_FILE_NAME
import app.kira.core.data.preferences.createPreferencesDataStore
import okio.Path.Companion.toOkioPath
import java.io.File

/**
 * Android production storage, at exactly the paths used before 2A-bis:
 * - database: context.getDatabasePath("kira.db")
 * - preferences: files/datastore/kira_preferences.preferences_pb
 */
fun KiraDataLayer.Companion.create(context: Context): KiraDataLayer {
    val appContext = context.applicationContext
    return KiraDataLayer(
        database = KiraDatabase.build(appContext),
        preferencesStore = createPreferencesDataStore(androidPreferencesFile(appContext).toOkioPath()),
    )
}

/** Location of the preferences file on Android. Unchanged since phase 2A. */
fun androidPreferencesFile(context: Context): File =
    File(context.applicationContext.filesDir, "datastore/$PREFERENCES_FILE_NAME")

/**
 * Throw-away storage for tests: an in-memory database and a preferences file chosen by the
 * caller (usually a temporary folder).
 */
fun KiraDataLayer.Companion.inMemory(context: Context, preferencesFile: File): KiraDataLayer = KiraDataLayer(
    database = KiraDatabase.build(context.applicationContext, name = null),
    preferencesStore = createPreferencesDataStore(preferencesFile.toOkioPath()),
)
