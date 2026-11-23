package com.ofirtal.shabbatalarm.ui.alarms

import com.ofirtal.shabbatalarm.data.alarm.Alarm
import java.time.DayOfWeek
import java.time.LocalTime

/** The most extra Shabbat rings a user can choose. */
const val MAX_EXTRA_RINGS = 3

/** The longest label allowed, so it fits nicely in the list. */
const val MAX_LABEL_LENGTH = 30

/** The ring lengths a user can choose, in seconds. */
val RING_LENGTH_OPTIONS = listOf(15, 30, 60, 120)

/**
 * What the user is filling in, in the add/edit panel.
 * It's kept apart from the saved alarm, so Cancel simply throws it away.
 *
 * @property id 0 = a new alarm. Otherwise, the alarm being edited.
 * @property hour Always 0–23.
 */
data class AlarmEditorState(
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val days: Set<DayOfWeek> = emptySet(),
    val label: String = "",
    val extraRings: Int = Alarm.DEFAULT_EXTRA_RINGS,
    val ringSeconds: Int = Alarm.DEFAULT_RING_SECONDS,
    val soundUri: String? = null,
) {
    val isNew: Boolean
        get() = id == 0L

    fun withTime(time: LocalTime): AlarmEditorState =
        copy(hour = time.hour, minute = time.minute)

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
        ringSeconds = ringSeconds,
        soundUri = soundUri,
    )

    companion object {
        /** Starts a new alarm at the given time (the current time, when the panel opens). */
        fun newAt(time: LocalTime) = AlarmEditorState(hour = time.hour, minute = time.minute)

        /** Starts editing an existing alarm. */
        fun from(alarm: Alarm) = AlarmEditorState(
            id = alarm.id,
            hour = alarm.hour,
            minute = alarm.minute,
            days = alarm.days,
            label = alarm.label,
            extraRings = alarm.extraRings,
            ringSeconds = alarm.ringSeconds,
            soundUri = alarm.soundUri,
        )
    }
}
