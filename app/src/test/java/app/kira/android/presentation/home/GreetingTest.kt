package app.kira.android.presentation.home

import app.kira.android.R
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class GreetingTest {

    @Test
    fun `day part boundaries follow the Spanish convention`() {
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime.of(4, 59)))
        assertEquals(Greeting.DayPart.Morning, Greeting.dayPart(LocalTime.of(5, 0)))
        assertEquals(Greeting.DayPart.Morning, Greeting.dayPart(LocalTime.of(11, 59)))
        assertEquals(Greeting.DayPart.Afternoon, Greeting.dayPart(LocalTime.of(12, 0)))
        assertEquals(Greeting.DayPart.Afternoon, Greeting.dayPart(LocalTime.of(19, 59)))
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime.of(20, 0)))
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime.MIDNIGHT))
    }

    @Test
    fun `greeting resource matches the day part`() {
        assertEquals(R.string.greeting_morning, Greeting.greetingRes(LocalTime.of(8, 30)))
        assertEquals(R.string.greeting_afternoon, Greeting.greetingRes(LocalTime.of(15, 0)))
        assertEquals(R.string.greeting_night, Greeting.greetingRes(LocalTime.of(23, 10)))
    }

    @Test
    fun `date is written in Spanish with a capitalised weekday`() {
        assertEquals("Jueves, 10 de diciembre", Greeting.formatDate(LocalDate.of(2026, 12, 10)))
        assertEquals("Domingo, 1 de marzo", Greeting.formatDate(LocalDate.of(2026, 3, 1)))
    }
}
