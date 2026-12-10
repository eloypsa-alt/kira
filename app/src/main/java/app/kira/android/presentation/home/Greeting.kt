package app.kira.android.presentation.home

import androidx.annotation.StringRes
import app.kira.android.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Pure presentation logic for the Inicio header. Kept free of Android types so it is unit-tested on the JVM. */
object Greeting {

    enum class DayPart { Morning, Afternoon, Night }

    /** 05:00–11:59 morning, 12:00–19:59 afternoon, otherwise night (Spanish convention). */
    fun dayPart(time: LocalTime): DayPart = when (time.hour) {
        in 5..11 -> DayPart.Morning
        in 12..19 -> DayPart.Afternoon
        else -> DayPart.Night
    }

    @StringRes
    fun greetingRes(time: LocalTime): Int = when (dayPart(time)) {
        DayPart.Morning -> R.string.greeting_morning
        DayPart.Afternoon -> R.string.greeting_afternoon
        DayPart.Night -> R.string.greeting_night
    }

    private val SpanishLocale: Locale = Locale.forLanguageTag("es")
    private val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", SpanishLocale)

    /** "Jueves, 10 de diciembre". */
    fun formatDate(date: LocalDate): String =
        DateFormat.format(date).replaceFirstChar { it.titlecase(SpanishLocale) }
}
