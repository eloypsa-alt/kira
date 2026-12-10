package app.kira.android.di

import android.content.Context
import app.kira.core.data.KiraDataLayer
import app.kira.core.domain.common.IdGenerator
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/**
 * Container for tests: same wiring as production, but over an in-memory database, a
 * temporary preferences file, a fixed clock and predictable ids.
 */
fun testAppContainer(
    context: Context,
    preferencesDir: File,
    clock: Clock = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneId.of("America/Santiago")),
): Pair<AppContainer, KiraDataLayer> {
    val data = KiraDataLayer.inMemory(context, File(preferencesDir, "test_preferences.preferences_pb"))
    var next = 0
    return DefaultAppContainer(data, clock, IdGenerator { "test-id-${++next}" }) to data
}
