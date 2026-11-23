package com.ofirtal.shabbatalarm.ui.alarms

import com.ofirtal.shabbatalarm.data.alarm.Alarm
import java.time.DayOfWeek

/** The most extra Shabbat rings a user can choose. */
const val MAX_EXTRA_RINGS = 3

/** The longest label allowed, so it fits nicely in the list. */
const val MAX_LABEL_LENGTH = 30

/**
 * What the user is filling in, in the add/edit panel.
 * It's kept apart from the saved alarm, so Cancel simply throws it away.
 *
 * @property id 0 = a new alarm. Otherwise, the alarm being edited.
 */
data class AlarmEditorState(
    val id: Long = 0,
    val hour: Int = 7,
    val minute: Int = 0,
    val days: Set<DayOfWeek> = emptySet(),
    val label: String = "",
    val extraRings: Int = Alarm.DEFAULT_EXTRA_RINGS,
) {
    val isNew: Boolean
        get() = id == 0L

    /** Tap a day: selects it, or unselects it if it was already selected. */
    fun withDayToggled(day: DayOfWeek): AlarmEditorState =
        copy(days = if (day in days) days - day else days + day)

    fun withLabel(text: String): AlarmEditorState =
        copy(label = text.take(MAX_LABEL_LENGTH))

    fun withExtraRings(count: Int): AlarmEditorState =
        copy(extraRings = count.coerceIn(0, MAX_EXTRA_RINGS))

    /** The alarm to save. Saving always turns it on. */
    fun toAlarm(): Alarm = Alarm(
        id = id,
        hour = hour,
        minute = minute,
        days = days,
        label = label.trim(),
        enabled = true,
        extraRings = extraRings,
    )

    companion object {
        /** Starts editing an existing alarm. */
        fun from(alarm: Alarm) = AlarmEditorState(
            id = alarm.id,
            hour = alarm.hour,
            minute = alarm.minute,
            days = alarm.days,
            label = alarm.label,
            extraRings = alarm.extraRings,
        )
    }
}
