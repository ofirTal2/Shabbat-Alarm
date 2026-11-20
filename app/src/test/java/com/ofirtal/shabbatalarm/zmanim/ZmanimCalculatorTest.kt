package com.ofirtal.shabbatalarm.zmanim

import com.kosherjava.zmanim.hebrewcalendar.JewishDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

class ZmanimCalculatorTest {

    private val calculator = ZmanimCalculator() // Jerusalem, GRA

    private val wednesday = LocalDate.of(2026, 11, 18)
    private val friday = LocalDate.of(2026, 11, 20)
    private val shabbat = LocalDate.of(2026, 11, 21)

    private fun types(date: LocalDate) = calculator.zmanimFor(date).map { it.type }

    private fun timeOf(date: LocalDate, type: ZmanType) =
        calculator.zmanimFor(date).first { it.type == type }.time

    @Test
    fun datesAreTheRightWeekdays() {
        assertEquals(DayOfWeek.WEDNESDAY, wednesday.dayOfWeek)
        assertEquals(DayOfWeek.FRIDAY, friday.dayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, shabbat.dayOfWeek)
    }

    @Test
    fun zmanimAreInTimeOrder() {
        for (date in listOf(wednesday, friday, shabbat)) {
            val times = calculator.zmanimFor(date).map { it.time }
            assertEquals("zmanim on $date are out of order", times.sorted(), times)
        }
    }

    @Test
    fun weekdayHasNoCandleLightingOrHavdalah() {
        val types = types(wednesday)
        assertFalse(ZmanType.CANDLE_LIGHTING in types)
        assertFalse(ZmanType.HAVDALAH in types)
    }

    @Test
    fun fridayHasCandleLighting40MinutesBeforeSunset() {
        assertTrue(ZmanType.CANDLE_LIGHTING in types(friday))
        assertFalse(ZmanType.HAVDALAH in types(friday))

        val candles = timeOf(friday, ZmanType.CANDLE_LIGHTING)
        val sunset = timeOf(friday, ZmanType.SUNSET)
        assertEquals(Duration.ofMinutes(40), Duration.between(candles, sunset))
    }

    @Test
    fun shabbatHasHavdalahButNoCandleLighting() {
        assertTrue(ZmanType.HAVDALAH in types(shabbat))
        assertFalse(ZmanType.CANDLE_LIGHTING in types(shabbat))
    }

    @Test
    fun erevRoshHashanaHasCandleLighting() {
        // 29 Elul 5787 = the day before Rosh Hashana 5788
        val erevRoshHashana = JewishDate(5787, JewishDate.ELUL, 29).localDate
        assertTrue(ZmanType.CANDLE_LIGHTING in types(erevRoshHashana))
    }

    @Test
    fun sunriseInJerusalemIsAtAReasonableTime() {
        // In late November, sunrise in Jerusalem is around 06:15.
        val sunrise = timeOf(wednesday, ZmanType.SUNRISE).toLocalTime()
        assertTrue("sunrise was $sunrise", sunrise.isAfter(LocalTime.of(5, 45)))
        assertTrue("sunrise was $sunrise", sunrise.isBefore(LocalTime.of(6, 45)))
    }
}
