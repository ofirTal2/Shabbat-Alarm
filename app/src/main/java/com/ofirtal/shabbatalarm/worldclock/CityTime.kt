package com.ofirtal.shabbatalarm.worldclock

import com.ofirtal.shabbatalarm.location.WorldClockCity
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/** Which day it is in the city, compared to the phone's day. */
enum class DayDifference { YESTERDAY, TODAY, TOMORROW }

/**
 * The current time in one World Clock city, compared to the phone.
 *
 * @property minutesAhead How far ahead of the phone the city is. Negative = behind.
 * e.g. New York vs. Israel in winter = -420 (7 hours behind). Mumbai vs. Israel = +210 (3:30 ahead).
 */
data class CityTime(
    val city: WorldClockCity,
    val time: ZonedDateTime,
    val day: DayDifference,
    val minutesAhead: Int,
)

/**
 * Works out the time in [city] at the moment [now], compared to the phone's time zone.
 * Plain Kotlin, no Android, so it is easy to test.
 * Daylight saving time is handled by Java's time zones automatically.
 */
fun cityTime(city: WorldClockCity, now: Instant, phoneZone: ZoneId): CityTime {
    val phoneTime = now.atZone(phoneZone)
    val cityTime = now.atZone(city.zoneId)

    val daysApart = ChronoUnit.DAYS.between(phoneTime.toLocalDate(), cityTime.toLocalDate())
    val day = when {
        daysApart > 0 -> DayDifference.TOMORROW
        daysApart < 0 -> DayDifference.YESTERDAY
        else -> DayDifference.TODAY
    }

    // The "offset" is how far a time zone is from UTC (world standard time), e.g. Israel = +2:00 in winter.
    val secondsAhead = cityTime.offset.totalSeconds - phoneTime.offset.totalSeconds

    return CityTime(city, cityTime, day, minutesAhead = secondsAhead / 60)
}
