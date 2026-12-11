package app.kira.android.di

import android.content.Context
import app.kira.core.data.KiraDataLayer
import app.kira.core.data.inMemory
import app.kira.core.domain.common.IdGenerator
import java.io.File
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Container for tests: same wiring as production, but over an in-memory database, a
 * temporary preferences file, a fixed clock and predictable ids.
 */
fun testAppContainer(
    context: Context,
    preferencesDir: File,
    clock: Clock = fixedClock(Instant.parse("2026-12-10T12:00:00Z")),
    timeZone: TimeZone = TimeZone.of("America/Santiago"),
): Pair<AppContainer, KiraDataLayer> {
    val data = KiraDataLayer.inMemory(context, File(preferencesDir, "test_preferences.preferences_pb"))
    var next = 0
    return DefaultAppContainer(data, clock, timeZone, IdGenerator { "test-id-${++next}" }) to data
}

/** A clock that always reads [instant]. */
fun fixedClock(instant: Instant): Clock = object : Clock {
    override fun now(): Instant = instant
}
