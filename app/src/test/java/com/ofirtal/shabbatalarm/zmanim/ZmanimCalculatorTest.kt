package com.ofirtal.shabbatalarm.zmanim

import com.kosherjava.zmanim.hebrewcalendar.JewishDate
import com.ofirtal.shabbatalarm.location.Cities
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
    fun newYorkLightsCandles18MinutesBeforeSunset() {
        val newYork = ZmanimCalculator(Cities.NEW_YORK).zmanimFor(friday)
        val candles = newYork.first { it.type == ZmanType.CANDLE_LIGHTING }.time
        val sunset = newYork.first { it.type == ZmanType.SUNSET }.time
        assertEquals(Duration.ofMinutes(18), Duration.between(candles, sunset))
    }

    @Test
    fun newYorkTimesAreInNewYorkTime() {
        val sunrise = ZmanimCalculator(Cities.NEW_YORK).zmanimFor(wednesday)
            .first { it.type == ZmanType.SUNRISE }.time
        assertEquals(Cities.NEW_YORK.zoneId, sunrise.zone)
    }

    @Test
    fun shavuotIsOneDayInIsraelAndTwoDaysAbroad() {
        // Shavuot 5788: 6 Sivan is a Wednesday, 7 Sivan a Thursday (no Shabbat nearby).
        val sixSivan = JewishDate(5788, JewishDate.SIVAN, 6).localDate
        val sevenSivan = sixSivan.plusDays(1)
        assertEquals(DayOfWeek.WEDNESDAY, sixSivan.dayOfWeek)

        val jerusalem = ZmanimCalculator(Cities.JERUSALEM)
        val newYork = ZmanimCalculator(Cities.NEW_YORK)

        // In Israel, Shavuot ends after one day.
        assertTrue(ZmanType.HAVDALAH in jerusalem.zmanimFor(sixSivan).map { it.type })
        assertFalse(ZmanType.HAVDALAH in jerusalem.zmanimFor(sevenSivan).map { it.type })

        // Abroad, there is a second day, so Havdalah is a day later.
        assertFalse(ZmanType.HAVDALAH in newYork.zmanimFor(sixSivan).map { it.type })
        assertTrue(ZmanType.HAVDALAH in newYork.zmanimFor(sevenSivan).map { it.type })
    }

    @Test
    fun roundingDownDropsTheSeconds() {
        val time = timeOf(friday, ZmanType.SUNSET).withHour(8).withMinute(47).withSecond(59)
        assertEquals(LocalTime.of(8, 47), time.roundToMinute(up = false).toLocalTime())
    }

    @Test
    fun roundingUpGoesToTheNextMinute() {
        val time = timeOf(friday, ZmanType.SUNSET).withHour(17).withMinute(15).withSecond(1)
        assertEquals(LocalTime.of(17, 16), time.roundToMinute(up = true).toLocalTime())
    }

    @Test
    fun exactMinuteStaysTheSameWhenRoundingUp() {
        val time = timeOf(friday, ZmanType.SUNSET).withHour(15).withMinute(57).withSecond(0).withNano(0)
        assertEquals(LocalTime.of(15, 57), time.roundToMinute(up = true).toLocalTime())
    }

    @Test
    fun latestShemaRoundsDownAndNightfallRoundsUp() {
        assertFalse(ZmanType.SOF_ZMAN_SHMA.roundUp)
        assertFalse(ZmanType.CANDLE_LIGHTING.roundUp)
        assertTrue(ZmanType.TZAIS.roundUp)
        assertTrue(ZmanType.HAVDALAH.roundUp)
    }

    @Test
    fun sunriseInJerusalemIsAtAReasonableTime() {
        // In late November, sunrise in Jerusalem is around 06:15.
        val sunrise = timeOf(wednesday, ZmanType.SUNRISE).toLocalTime()
        assertTrue("sunrise was $sunrise", sunrise.isAfter(LocalTime.of(5, 45)))
        assertTrue("sunrise was $sunrise", sunrise.isBefore(LocalTime.of(6, 45)))
    }
}
