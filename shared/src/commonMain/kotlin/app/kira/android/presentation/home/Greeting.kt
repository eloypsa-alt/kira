package app.kira.android.presentation.home

import org.jetbrains.compose.resources.StringResource
import app.kira.shared.resources.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month

/**
 * Pure presentation logic for the Inicio header. Multiplatform since Phase 2A-ter: it uses
 * kotlinx-datetime and writes the Spanish names itself instead of java.time and java.util.Locale.
 * GreetingEquivalenceTest proves the date is identical to the java.time output it replaces.
 */
object Greeting {

    enum class DayPart { Morning, Afternoon, Night }

    /** 05:00–11:59 morning, 12:00–19:59 afternoon, otherwise night (Spanish convention). */
    fun dayPart(time: LocalTime): DayPart = when (time.hour) {
        in 5..11 -> DayPart.Morning
        in 12..19 -> DayPart.Afternoon
        else -> DayPart.Night
    }

    fun greetingRes(time: LocalTime): StringResource = when (dayPart(time)) {
        DayPart.Morning -> Res.string.greeting_morning
        DayPart.Afternoon -> Res.string.greeting_afternoon
        DayPart.Night -> Res.string.greeting_night
    }

    private val Weekdays = mapOf(
        DayOfWeek.MONDAY to "lunes",
        DayOfWeek.TUESDAY to "martes",
        DayOfWeek.WEDNESDAY to "miércoles",
        DayOfWeek.THURSDAY to "jueves",
        DayOfWeek.FRIDAY to "viernes",
        DayOfWeek.SATURDAY to "sábado",
        DayOfWeek.SUNDAY to "domingo",
    )

    private val Months = mapOf(
        Month.JANUARY to "enero",
        Month.FEBRUARY to "febrero",
        Month.MARCH to "marzo",
        Month.APRIL to "abril",
        Month.MAY to "mayo",
        Month.JUNE to "junio",
        Month.JULY to "julio",
        Month.AUGUST to "agosto",
        Month.SEPTEMBER to "septiembre",
        Month.OCTOBER to "octubre",
        Month.NOVEMBER to "noviembre",
        Month.DECEMBER to "diciembre",
    )

    /** "Jueves, 10 de diciembre". */
    fun formatDate(date: LocalDate): String {
        val weekday = Weekdays.getValue(date.dayOfWeek).replaceFirstChar { it.uppercaseChar() }
        return "$weekday, ${date.day} de ${Months.getValue(date.month)}"
    }
}
