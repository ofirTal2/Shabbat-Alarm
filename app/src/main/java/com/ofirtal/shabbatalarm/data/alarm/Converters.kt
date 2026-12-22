package com.ofirtal.shabbatalarm.data.alarm

import androidx.room.TypeConverter
import java.time.DayOfWeek

/**
 * Stores an alarm's repeat days as one number, where each bit is a day (a bitmask):
 *   Monday = 1, Tuesday = 2, Wednesday = 4, Thursday = 8, Friday = 16, Saturday = 32, Sunday = 64.
 *   e.g. Sunday + Monday = 64 + 1 = 65.
 */
class Converters {

    @TypeConverter
    fun daysToNumber(days: Set<DayOfWeek>): Int =
        days.sumOf { day -> bitFor(day) }

    @TypeConverter
    fun numberToDays(number: Int): Set<DayOfWeek> =
        DayOfWeek.entries.filter { day -> number and bitFor(day) != 0 }.toSet()

    /** Monday → 1, Tuesday → 2, Wednesday → 4, ... */
    private fun bitFor(day: DayOfWeek): Int = 1 shl (day.value - 1)
}
