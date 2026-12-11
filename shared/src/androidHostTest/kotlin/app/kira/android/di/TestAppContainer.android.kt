package app.kira.android.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.kira.core.data.KiraDataLayer
import app.kira.core.data.inMemory
import java.io.File
import java.nio.file.Files

actual fun testDataLayer(): KiraDataLayer {
    val dir = Files.createTempDirectory("kira-test").toFile().apply { deleteOnExit() }
    return KiraDataLayer.inMemory(
        ApplicationProvider.getApplicationContext<Context>(),
        File(dir, "test_preferences.preferences_pb"),
    )
}
