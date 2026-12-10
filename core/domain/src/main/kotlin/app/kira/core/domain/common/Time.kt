package app.kira.core.domain.common

import java.time.Clock
import java.time.Instant
import java.util.UUID

/** Source of new stable ids. Replaceable in tests. */
fun interface IdGenerator {
    fun newId(): String

    companion object {
        val Uuid = IdGenerator { UUID.randomUUID().toString() }
    }
}

fun Clock.nowInstant(): Instant = instant()
