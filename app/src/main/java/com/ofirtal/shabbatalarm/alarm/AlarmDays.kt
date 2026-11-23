package com.ofirtal.shabbatalarm.alarm

import java.time.DayOfWeek

/** The Jewish week order: Sunday first, Shabbat last. */
val WEEK_ORDER: List<DayOfWeek> = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)

/** How an alarm's repeat days should be shown. The screen turns this into text. */
sealed interface DaysDescription {
    /** No repeat days: rings one time. */
    data object Once : DaysDescription

    data object EveryDay : DaysDescription

    /** 3 or more days in a row, e.g. Sun–Thu. */
    data class Range(val first: DayOfWeek, val last: DayOfWeek) : DaysDescription

    /** Separate days, e.g. Sun, Tue, Fri. */
    data class Days(val days: List<DayOfWeek>) : DaysDescription
}

/** Works out the shortest clear way to show the days. Plain Kotlin, so it is easy to test. */
fun describeDays(days: Set<DayOfWeek>): DaysDescription {
    if (days.isEmpty()) return DaysDescription.Once
    if (days.size == WEEK_ORDER.size) return DaysDescription.EveryDay

    val ordered = WEEK_ORDER.filter { it in days }
    val firstIndex = WEEK_ORDER.indexOf(ordered.first())
    val lastIndex = WEEK_ORDER.indexOf(ordered.last())
    // If the distance from first to last matches the count, there are no gaps.
    val noGaps = lastIndex - firstIndex + 1 == ordered.size

    return if (noGaps && ordered.size >= 3) {
        DaysDescription.Range(ordered.first(), ordered.last())
    } else {
        DaysDescription.Days(ordered)
    }
}
