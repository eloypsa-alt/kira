package app.kira.android.presentation.home

import app.kira.shared.resources.*
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class GreetingTest {

    @Test
    fun `day part boundaries follow the Spanish convention`() {
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime(4, 59)))
        assertEquals(Greeting.DayPart.Morning, Greeting.dayPart(LocalTime(5, 0)))
        assertEquals(Greeting.DayPart.Morning, Greeting.dayPart(LocalTime(11, 59)))
        assertEquals(Greeting.DayPart.Afternoon, Greeting.dayPart(LocalTime(12, 0)))
        assertEquals(Greeting.DayPart.Afternoon, Greeting.dayPart(LocalTime(19, 59)))
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime(20, 0)))
        assertEquals(Greeting.DayPart.Night, Greeting.dayPart(LocalTime(0, 0)))
    }

    @Test
    fun `greeting resource matches the day part`() {
        assertEquals(Res.string.greeting_morning, Greeting.greetingRes(LocalTime(8, 30)))
        assertEquals(Res.string.greeting_afternoon, Greeting.greetingRes(LocalTime(15, 0)))
        assertEquals(Res.string.greeting_night, Greeting.greetingRes(LocalTime(23, 10)))
    }

    @Test
    fun `date is written in Spanish with a capitalised weekday`() {
        assertEquals("Jueves, 10 de diciembre", Greeting.formatDate(LocalDate(2026, 12, 10)))
        assertEquals("Domingo, 1 de marzo", Greeting.formatDate(LocalDate(2026, 3, 1)))
    }
}
