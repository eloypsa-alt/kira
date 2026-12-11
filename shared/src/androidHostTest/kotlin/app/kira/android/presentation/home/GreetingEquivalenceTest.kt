package app.kira.android.presentation.home

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toKotlinLocalDate
import kotlinx.datetime.toLocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Phase 2A-ter: the multiplatform date (kotlinx-datetime and Spanish names written by KIRA) must be
 * identical to the java.time output it replaces. Runs on the JVM only, where java.time exists.
 *
 * Every day of 2026 and 2027 is checked (all 7 weekdays and all 12 months), each one from a fixed
 * instant read in fixed time zones, the same path Inicio uses (clock → time zone → local date).
 */
class GreetingEquivalenceTest {

    private val spanish = Locale.forLanguageTag("es")
    private val javaFormat = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", spanish)

    @Test
    fun `spanish date matches java time for every day, weekday and month`() {
        val zones = listOf("America/Santiago", "Europe/Madrid", "UTC", "Pacific/Kiritimati")
        val weekdays = mutableSetOf<String>()
        val months = mutableSetOf<String>()
        var day = java.time.LocalDate.of(2026, 1, 1)
        while (day.year < 2028) {
            for (zone in zones) {
                // 15:00 local time on that day, as an instant, read back through the same path as Inicio.
                val instant = Instant.fromEpochSeconds(day.atTime(15, 0).atZone(ZoneId.of(zone)).toEpochSecond())
                val local = instant.toLocalDateTime(TimeZone.of(zone)).date
                assertEquals(day.toKotlinLocalDate(), local)
                val expected = javaFormat.format(day).replaceFirstChar { it.titlecase(spanish) }
                assertEquals("$day in $zone", expected, Greeting.formatDate(local))
            }
            weekdays += day.dayOfWeek.name
            months += day.month.name
            day = day.plusDays(1)
        }
        assertEquals(7, weekdays.size)
        assertEquals(12, months.size)
    }
}
