package com.ofirtal.shabbatalarm.worldclock

import com.ofirtal.shabbatalarm.location.WorldClockCities
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class CityTimeTest {

    private val israel = ZoneId.of("Asia/Jerusalem")
    private fun city(id: String) = WorldClockCities.byId(id)!!

    /** A moment, given as a time in Israel. */
    private fun israelTime(year: Int, month: Int, day: Int, hour: Int, minute: Int) =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, israel).toInstant()

    @Test
    fun newYorkIsSevenHoursBehindInWinter() {
        val result = cityTime(city("new_york"), israelTime(2026, 11, 20, 12, 0), israel)
        assertEquals(-7 * 60, result.minutesAhead)
        assertEquals(LocalTime.of(5, 0), result.time.toLocalTime())
        assertEquals(DayDifference.TODAY, result.day)
    }

    @Test
    fun mumbaiIsThreeAndAHalfHoursAhead() {
        val result = cityTime(city("mumbai"), israelTime(2026, 11, 20, 12, 0), israel)
        assertEquals(3 * 60 + 30, result.minutesAhead)
    }

    @Test
    fun tokyoIsTomorrowLateAtNight() {
        // 23:00 Friday in Israel = 06:00 Saturday in Tokyo
        val result = cityTime(city("tokyo"), israelTime(2026, 11, 20, 23, 0), israel)
        assertEquals(DayDifference.TOMORROW, result.day)
        assertEquals(LocalTime.of(6, 0), result.time.toLocalTime())
    }

    @Test
    fun losAngelesIsYesterdayEarlyInTheMorning() {
        // 05:00 Friday in Israel = 19:00 Thursday in Los Angeles
        val result = cityTime(city("los_angeles"), israelTime(2026, 11, 20, 5, 0), israel)
        assertEquals(DayDifference.YESTERDAY, result.day)
    }

    @Test
    fun sameCityIsSameTime() {
        val result = cityTime(city("jerusalem"), israelTime(2026, 11, 20, 12, 0), israel)
        assertEquals(0, result.minutesAhead)
        assertEquals(DayDifference.TODAY, result.day)
    }

    @Test
    fun daylightSavingTimeChangesTheDifference() {
        // Late March: the USA already moved its clocks forward, Israel not yet → only 6 hours apart.
        val result = cityTime(city("new_york"), israelTime(2026, 3, 20, 12, 0), israel)
        assertEquals(-6 * 60, result.minutesAhead)
    }
}
