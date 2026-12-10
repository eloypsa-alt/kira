package app.kira.core.domain.common

import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid as KotlinUuid

/** Source of new stable ids. Replaceable in tests. */
fun interface IdGenerator {
    fun newId(): String

    companion object {
        @OptIn(ExperimentalUuidApi::class)
        val Uuid = IdGenerator { KotlinUuid.random().toString() }
    }
}

fun Clock.nowInstant(): Instant = now()
