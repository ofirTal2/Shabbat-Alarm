package com.ofirtal.shabbatalarm.data.alarm

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * One alarm. Each Alarm is one row in the "alarms" table of the database.
 *
 * @Entity tells Room: "make a table from this class". Every `val` becomes a column.
 */
@Entity(tableName = "alarms")
data class Alarm(
    /** A unique number for each alarm. 0 = new alarm; Room gives it a real number when saved. */
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    /** The days it repeats on. Empty = rings only once. */
    val days: Set<DayOfWeek> = emptySet(),
    /** Optional name, e.g. "Shacharit". */
    val label: String = "",
    val enabled: Boolean = true,
    /**
     * No-touch mode (Shabbat / holidays): how many more times it rings by itself,
     * 5 minutes apart, after the first ring. 0 = rings only once.
     */
    val extraRings: Int = DEFAULT_EXTRA_RINGS,
) {
    /** The time as one value. No backing field, so Room doesn't make it a column. */
    val time: LocalTime
        get() = LocalTime.of(hour, minute)

    val repeats: Boolean
        get() = days.isNotEmpty()

    companion object {
        const val DEFAULT_EXTRA_RINGS = 1
    }
}
