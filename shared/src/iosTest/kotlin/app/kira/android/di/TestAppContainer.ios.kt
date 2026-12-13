package app.kira.android.di

import app.kira.core.data.KiraDataLayer
import app.kira.core.data.create
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory

@OptIn(ExperimentalUuidApi::class)
actual fun testDataLayer(): KiraDataLayer {
    // A new folder inside the simulator app's own temporary directory, which the system empties;
    // never the app's real storage (Application Support).
    val dir = NSTemporaryDirectory().toPath() / "kira-test-${Uuid.random()}"
    FileSystem.SYSTEM.createDirectories(dir)
    return KiraDataLayer.create(directory = dir)
}
