package com.rafaelsoh.dime.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.hours

class DimeCalendarTest {
    private val saoPaulo = TimeZone.of("America/Sao_Paulo")

    // Wednesday 2026-12-16 15:30 local time.
    private val wednesday = LocalDateTime(2026, 12, 16, 15, 30).toInstant(saoPaulo)

    @Test
    fun weekStartsOnSundayWhenFirstWeekdayIsOne() {
        val calendar = DimeCalendar(saoPaulo, firstWeekday = 1)

        assertEquals(LocalDateTime(2026, 12, 13, 0, 0).toInstant(saoPaulo), calendar.startOfWeek(wednesday))
    }

    @Test
    fun weekStartsOnMondayWhenFirstWeekdayIsTwo() {
        val calendar = DimeCalendar(saoPaulo, firstWeekday = 2)

        assertEquals(LocalDateTime(2026, 12, 14, 0, 0).toInstant(saoPaulo), calendar.startOfWeek(wednesday))
    }

    @Test
    fun weekStartingTodayStartsAtMidnightToday() {
        val calendar = DimeCalendar(saoPaulo, firstWeekday = 4)

        assertEquals(LocalDateTime(2026, 12, 16, 0, 0).toInstant(saoPaulo), calendar.startOfWeek(wednesday))
    }

    @Test
    fun weekStartingTomorrowStartsSixDaysAgo() {
        val calendar = DimeCalendar(saoPaulo, firstWeekday = 5)

        assertEquals(LocalDateTime(2026, 12, 10, 0, 0).toInstant(saoPaulo), calendar.startOfWeek(wednesday))
    }

    @Test
    fun monthStartsOnTheFirstAtLocalMidnight() {
        val calendar = DimeCalendar(saoPaulo, firstWeekday = 1)

        assertEquals(LocalDateTime(2026, 12, 1, 0, 0).toInstant(saoPaulo), calendar.startOfMonth(wednesday))
    }

    @Test
    fun firstWeekdayOutsideOneToSevenIsRejected() {
        assertFailsWith<IllegalArgumentException> { DimeCalendar(saoPaulo, firstWeekday = 0) }
        assertFailsWith<IllegalArgumentException> { DimeCalendar(saoPaulo, firstWeekday = 8) }
    }

    @Test
    fun fakeClockAdvancesOnlyWhenTold() {
        val clock = FakeClock(wednesday)

        clock.advanceBy(2.hours)

        assertEquals(wednesday + 2.hours, clock.now())
    }
}
