package com.ofirtal.shabbatalarm.data.alarm

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun noDaysIsZero() {
        assertEquals(0, converters.daysToNumber(emptySet()))
        assertEquals(emptySet<DayOfWeek>(), converters.numberToDays(0))
    }

    @Test
    fun eachDayHasItsOwnBit() {
        assertEquals(1, converters.daysToNumber(setOf(MONDAY)))
        assertEquals(32, converters.daysToNumber(setOf(SATURDAY)))
        assertEquals(64, converters.daysToNumber(setOf(SUNDAY)))
    }

    @Test
    fun everySetOfDaysComesBackTheSame() {
        // Try all 128 possible combinations of days.
        for (number in 0 until 128) {
            val days = converters.numberToDays(number)
            assertEquals(number, converters.daysToNumber(days))
        }
    }

    @Test
    fun sundayToThursday() {
        val sundayToThursday = setOf(SUNDAY, MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, THURSDAY)
        val number = converters.daysToNumber(sundayToThursday)
        assertEquals(sundayToThursday, converters.numberToDays(number))
        assertEquals(false, FRIDAY in converters.numberToDays(number))
    }

    @Test
    fun newAlarmHasOneExtraRingByDefault() {
        val alarm = Alarm(hour = 6, minute = 30)
        assertEquals(1, alarm.extraRings)
        assertEquals(true, alarm.enabled)
        assertEquals(false, alarm.repeats)
    }
}
