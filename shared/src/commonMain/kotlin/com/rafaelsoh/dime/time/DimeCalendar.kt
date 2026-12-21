package com.rafaelsoh.dime.time

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Calendar math in the user's time zone. [firstWeekday] uses Apple's numbering, as stored by the iOS app:
 * 1 is Sunday, 2 is Monday, up to 7 for Saturday.
 */
class DimeCalendar(
    val timeZone: TimeZone,
    val firstWeekday: Int,
) {
    init {
        require(firstWeekday in 1..DAYS_IN_WEEK) {
            "firstWeekday must be 1 (Sunday) to 7 (Saturday), was $firstWeekday"
        }
    }

    fun date(instant: Instant): LocalDate = instant.toLocalDateTime(timeZone).date

    fun startOfDay(instant: Instant): Instant = date(instant).atStartOfDayIn(timeZone)

    fun startOfWeek(instant: Instant): Instant {
        val date = date(instant)
        val daysSinceWeekStart = (date.dayOfWeek.appleWeekday - firstWeekday + DAYS_IN_WEEK) % DAYS_IN_WEEK
        return date.minus(DatePeriod(days = daysSinceWeekStart)).atStartOfDayIn(timeZone)
    }

    fun startOfMonth(instant: Instant): Instant {
        val date = date(instant)
        return LocalDate(date.year, date.month, 1).atStartOfDayIn(timeZone)
    }
}

private const val DAYS_IN_WEEK = 7

private val DayOfWeek.appleWeekday: Int
    get() = isoDayNumber % DAYS_IN_WEEK + 1
