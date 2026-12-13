package app.kira.android.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.kira.core.data.KiraDataLayer
import app.kira.core.data.inMemory
import java.io.File
import java.nio.file.Files

actual fun testDataLayer(): KiraDataLayer {
    // A new temporary folder per test, removed with everything inside when the test JVM exits.
    val dir = Files.createTempDirectory("kira-test").toFile()
    Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() })
    return KiraDataLayer.inMemory(
        ApplicationProvider.getApplicationContext<Context>(),
        File(dir, "test_preferences.preferences_pb"),
    )
}
