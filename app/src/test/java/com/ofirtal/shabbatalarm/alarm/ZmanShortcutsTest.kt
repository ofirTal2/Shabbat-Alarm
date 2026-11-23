package com.ofirtal.shabbatalarm.alarm

import com.ofirtal.shabbatalarm.location.Cities
import com.ofirtal.shabbatalarm.location.City
import com.ofirtal.shabbatalarm.zmanim.ZmanType
import com.ofirtal.shabbatalarm.zmanim.ZmanType.CANDLE_LIGHTING
import com.ofirtal.shabbatalarm.zmanim.ZmanType.HAVDALAH
import com.ofirtal.shabbatalarm.zmanim.ZmanType.SOF_ZMAN_SHMA
import com.ofirtal.shabbatalarm.zmanim.ZmanType.SOF_ZMAN_TFILA
import com.ofirtal.shabbatalarm.zmanim.ZmanType.SUNRISE
import com.ofirtal.shabbatalarm.zmanim.ZmanimCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ZmanShortcutsTest {

    private val israel = ZoneId.of("Asia/Jerusalem")
    private val wednesday = LocalDate.of(2026, 11, 18)
    private val friday = LocalDate.of(2026, 11, 20)
    private val shabbat = LocalDate.of(2026, 11, 21)

    private fun shortcuts(date: LocalDate, hour: Int, city: City = Cities.JERUSALEM) =
        zmanShortcuts(city, ZonedDateTime.of(date.atTime(hour, 0), israel).toInstant(), israel)

    private fun types(date: LocalDate, hour: Int) = shortcuts(date, hour).map { it.type }

    private fun sunrise(date: LocalDate, city: City) =
        ZmanimCalculator(city).zmanimFor(date)
            .first { it.type == ZmanType.SUNRISE }
            .displayTime.withZoneSameInstant(israel).toLocalTime()

    private val daily = listOf(SUNRISE, SOF_ZMAN_SHMA, SOF_ZMAN_TFILA)

    @Test
    fun regularDayHasTheThreeDailyPicks() {
        assertEquals(daily, types(wednesday, 3))
    }

    @Test
    fun fridayAddsCandleLighting() {
        assertEquals(daily + CANDLE_LIGHTING, types(friday, 3))
    }

    @Test
    fun fridayNightOffersShabbatEnds() {
        assertEquals(daily + HAVDALAH, types(friday, 20))
    }

    @Test
    fun shabbatDayOffersShabbatEnds() {
        val end = shortcuts(shabbat, 12).first { it.type == HAVDALAH }
        assertEquals(DayOfWeek.SATURDAY, end.day)
    }

    @Test
    fun afterShabbatEndsItIsARegularListAgain() {
        assertEquals(daily, types(shabbat, 22))
    }

    @Test
    fun beforeSunriseUsesTodaysSunrise() {
        val time = shortcuts(friday, 3).first { it.type == SUNRISE }.time
        assertEquals(sunrise(friday, Cities.JERUSALEM), time)
    }

    @Test
    fun afterSunriseUsesTomorrowsSunrise() {
        val time = shortcuts(friday, 12).first { it.type == SUNRISE }.time
        assertEquals(sunrise(shabbat, Cities.JERUSALEM), time)
    }

    @Test
    fun timeIsShownInThePhonesTimeZone() {
        // Phone in Israel, zmanim for New York: 3 AM Friday in Israel is still Thursday night there.
        val time = shortcuts(friday, 3, Cities.NEW_YORK).first { it.type == SUNRISE }.time
        assertEquals(sunrise(friday, Cities.NEW_YORK), time)
    }
}
