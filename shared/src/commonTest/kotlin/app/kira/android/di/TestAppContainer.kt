package app.kira.android.di

import app.kira.core.data.KiraDataLayer
import app.kira.core.domain.common.IdGenerator
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

/**
 * A fresh, isolated data layer for one test: in memory on Android, a new temporary folder on iOS.
 * Never the app's real storage.
 */
expect fun testDataLayer(): KiraDataLayer

/**
 * Container for tests: same wiring as production, but over [testDataLayer], a fixed clock and
 * predictable ids.
 */
fun testAppContainer(
    clock: Clock = fixedClock(Instant.parse("2026-12-10T12:00:00Z")),
    timeZone: TimeZone = TimeZone.of("America/Santiago"),
): Pair<AppContainer, KiraDataLayer> {
    val data = testDataLayer()
    var next = 0
    return DefaultAppContainer(data, clock, timeZone, IdGenerator { "test-id-${++next}" }) to data
}

/** A clock that always reads [instant]. */
fun fixedClock(instant: Instant): Clock = object : Clock {
    override fun now(): Instant = instant
}
