package com.ofirtal.shabbatalarm.alarm

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY

class AlarmDaysTest {

    @Test
    fun noDaysIsOnce() {
        assertEquals(DaysDescription.Once, describeDays(emptySet()))
    }

    @Test
    fun allDaysIsEveryDay() {
        assertEquals(DaysDescription.EveryDay, describeDays(WEEK_ORDER.toSet()))
    }

    @Test
    fun sundayToThursdayIsARange() {
        val days = setOf(THURSDAY, SUNDAY, TUESDAY, MONDAY, WEDNESDAY)
        assertEquals(DaysDescription.Range(SUNDAY, THURSDAY), describeDays(days))
    }

    @Test
    fun oneDayIsNotARange() {
        assertEquals(DaysDescription.Days(listOf(SATURDAY)), describeDays(setOf(SATURDAY)))
    }

    @Test
    fun twoDaysInARowAreListed() {
        assertEquals(DaysDescription.Days(listOf(FRIDAY, SATURDAY)), describeDays(setOf(SATURDAY, FRIDAY)))
    }

    @Test
    fun daysWithGapsAreListedInWeekOrder() {
        val days = setOf(FRIDAY, SUNDAY, TUESDAY)
        assertEquals(DaysDescription.Days(listOf(SUNDAY, TUESDAY, FRIDAY)), describeDays(days))
    }

    @Test
    fun shabbatAndSundayAreNotARangeBecauseTheWeekStartsOnSunday() {
        val days = setOf(SATURDAY, SUNDAY, MONDAY)
        assertEquals(DaysDescription.Days(listOf(SUNDAY, MONDAY, SATURDAY)), describeDays(days))
    }
}
