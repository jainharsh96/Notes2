package com.notes.shared.utils

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

object DateFormatter {

    val timeZone = TimeZone.currentSystemDefault()
    val months = listOf(
        "JANUARY",
        "FEBRUARY",
        "MARCH",
        "APRIL",
        "MAY",
        "JUNE",
        "JULY",
        "AUGUST",
        "SEPTEMBER",
        "OCTOBER",
        "NOVEMBER",
        "DECEMBER"
    ).map {
        it.substring(0, 3).lowercase()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

    //  "dd MMM yyyy"
    val NOTE_ONLY_DATE_FORMAT
        get() = LocalDateTime.Format {
            day()
            char(' ')
            monthName(MonthNames(months))
            char(' ')
            year()
        }

    //  "dd MMM yyyy hh:mm a"
    val NOTE_DATE_FORMAT
        get() = LocalDateTime.Format {
            day()
            char(' ')
            monthName(MonthNames(months))
            char(' ')
            year()
            char(' ')
            amPmHour()
            char(':')
            minute()
            char(' ')
            amPmMarker(am = "am", pm = "pm")
        }

    //  "dd MMM yyyy hh:mm:ss.123 a"
    val LOG_FORMAT
        get() = LocalDateTime.Format {
            dayOfMonth()
            char(' ')
            monthName(MonthNames(months))
            char(' ')
            year()
            char(' ')
            amPmHour()
            char(':')
            minute()
            char(':')
            second()
            char('.')
            secondFraction(3)
            char(' ')
            amPmMarker(am = "am", pm = "pm")
        }

    @OptIn(ExperimentalTime::class)
    fun format(dateTimeInMillis: Long, format: DateTimeFormat<LocalDateTime>): String {
        val instant = Instant.fromEpochMilliseconds(dateTimeInMillis)
        val dateTime = instant.toLocalDateTime(timeZone)
        return dateTime.format(format)
    }

    @OptIn(ExperimentalTime::class)
    fun formatInLong(date: String, format: DateTimeFormat<LocalDateTime>): Long {
        return LocalDateTime.parse(date, format).toInstant(timeZone).toEpochMilliseconds()
    }

    @OptIn(ExperimentalTime::class)
    fun currentDateTimeMillisecond() = Clock.System.now().toEpochMilliseconds()

    @OptIn(ExperimentalTime::class)
    fun currentDateTime(format: DateTimeFormat<LocalDateTime> = NOTE_DATE_FORMAT): String {
        return format(dateTimeInMillis = Clock.System.now().toEpochMilliseconds(), format = format)
    }

    fun addDays(
        dateTimeInMillis: Long,
        daysToAdd: Int
    ): Long {
        return dateTimeInMillis + daysToAdd.toLong() * 24 * 60 * 60 * 1000
    }

    @OptIn(ExperimentalTime::class)
    fun utcMillisToLocalMillis(utcMillis: Long): Long {
        val instant = Instant.fromEpochMilliseconds(utcMillis)
        val localZone = TimeZone.currentSystemDefault()

        // Get the timezone offset in milliseconds for that instant
        val offsetMillis = localZone.offsetAt(instant).totalSeconds * 1000L

        // Adjust UTC midnight to local midnight
        return utcMillis - offsetMillis
    }

    @OptIn(ExperimentalTime::class)
    fun localMillisToUtcMillis(localMillis: Long): Long {
        val localDateTime = Instant.fromEpochMilliseconds(localMillis).toLocalDateTime(timeZone)
        return localDateTime.toInstant(TimeZone.UTC).toEpochMilliseconds()
    }
}