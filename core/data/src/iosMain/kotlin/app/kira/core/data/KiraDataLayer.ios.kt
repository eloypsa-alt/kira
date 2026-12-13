package app.kira.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.db.buildKira
import app.kira.core.data.preferences.PREFERENCES_FILE_NAME
import app.kira.core.data.preferences.createPreferencesDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * iOS storage (ADR-017). Both files live in the app's private Library/Application Support,
 * which is not shown in the Files app and is included in the device backup:
 * - Library/Application Support/kira.db
 * - Library/Application Support/kira_preferences.preferences_pb
 * The database uses the SQLite bundled with androidx.sqlite (same version on every device).
 */
fun KiraDataLayer.Companion.create(): KiraDataLayer = iosDataLayer(iosApplicationSupportDirectory())

/**
 * Data layer rooted at a folder chosen by the caller. Only for tests (Phase 2A-ter): the UI tests
 * of :shared pass a new temporary folder. The app always uses [create] without arguments, so the
 * paths and file names above do not change.
 */
fun KiraDataLayer.Companion.create(directory: Path): KiraDataLayer = iosDataLayer(directory)

/** Library/Application Support of the app, created if it does not exist yet. */
@OptIn(ExperimentalForeignApi::class)
fun iosApplicationSupportDirectory(): Path {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val path = requireNotNull(url?.path) { "Application Support is not available" }
    return path.toPath()
}

/** Opens the database file at [path] with the shared configuration and the bundled driver. */
fun KiraDatabase.Companion.build(path: Path): KiraDatabase =
    Room.databaseBuilder<KiraDatabase>(name = path.toString()).buildKira(BundledSQLiteDriver())

/** Data layer rooted at [directory]; production passes Application Support, tests a subfolder. */
internal fun iosDataLayer(
    directory: Path,
    preferencesScope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): KiraDataLayer = KiraDataLayer(
    database = KiraDatabase.build(directory / KiraDatabase.FILE_NAME),
    preferencesStore = createPreferencesDataStore(directory / PREFERENCES_FILE_NAME, preferencesScope),
)
