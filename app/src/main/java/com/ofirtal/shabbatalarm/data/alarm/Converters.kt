package com.ofirtal.shabbatalarm.data.alarm

import androidx.room.TypeConverter
import java.time.DayOfWeek

/**
 * A database column can only hold simple things: numbers, text.
 * A "TypeConverter" tells Room how to turn other types into those and back.
 *
 * Days are saved as one number where each bit is a day (a "bitmask"):
 *   Monday = 1, Tuesday = 2, Wednesday = 4, Thursday = 8, Friday = 16, Saturday = 32, Sunday = 64.
 *   e.g. Sunday + Monday = 64 + 1 = 65.
 * Like using an int as a set of flags in C++.
 */
class Converters {

    @TypeConverter
    fun daysToNumber(days: Set<DayOfWeek>): Int =
        days.sumOf { day -> bitFor(day) }

    @TypeConverter
    fun numberToDays(number: Int): Set<DayOfWeek> =
        DayOfWeek.entries.filter { day -> number and bitFor(day) != 0 }.toSet()

    /** Monday (value 1) → 1, Tuesday (2) → 2, Wednesday (3) → 4, ... `shl` = C++'s `<<`. */
    private fun bitFor(day: DayOfWeek): Int = 1 shl (day.value - 1)
}
