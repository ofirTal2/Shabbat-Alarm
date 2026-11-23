package com.ofirtal.shabbatalarm.data.alarm

import androidx.room.ColumnInfo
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
     * Snooze: how many more times it can ring, 5 minutes apart. 0 = off.
     * Regular days: how many times Snooze can be pressed. Shabbat / holidays: it rings again by itself.
     */
    val extraRings: Int = DEFAULT_EXTRA_RINGS,
    /** No-touch mode: how many seconds each ring lasts before it stops by itself. */
    @ColumnInfo(defaultValue = "30") val ringSeconds: Int = DEFAULT_RING_SECONDS,
    /** The chosen alarm sound, as an Android address (URI). null = the phone's default alarm. */
    val soundUri: String? = null,
) {
    /** The time as one value. No backing field, so Room doesn't make it a column. */
    val time: LocalTime
        get() = LocalTime.of(hour, minute)

    val repeats: Boolean
        get() = days.isNotEmpty()

    companion object {
        const val DEFAULT_EXTRA_RINGS = 1
        const val DEFAULT_RING_SECONDS = 30
    }
}
