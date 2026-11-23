package com.ofirtal.shabbatalarm.ui.alarms

import com.ofirtal.shabbatalarm.data.alarm.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.LocalTime

class AlarmEditorStateTest {

    private fun stateAt(hour: Int, minute: Int = 0) = AlarmEditorState.newAt(LocalTime.of(hour, minute))

    @Test
    fun newAlarmStartsAtTheGivenTimeWithOneExtraRing() {
        val state = stateAt(15, 42)
        assertTrue(state.isNew)
        assertEquals(15, state.hour)
        assertEquals(42, state.minute)
        assertTrue(state.days.isEmpty())
        assertEquals(1, state.extraRings)
        assertEquals(30, state.ringSeconds)
        assertEquals(null, state.soundUri)
    }

    @Test
    fun tappingADayTwiceSelectsThenUnselectsIt() {
        val selected = stateAt(7).withDayToggled(SUNDAY)
        assertTrue(SUNDAY in selected.days)
        assertFalse(SUNDAY in selected.withDayToggled(SUNDAY).days)
    }

    @Test
    fun labelIsLimitedInLength() {
        val state = stateAt(7).withLabel("x".repeat(MAX_LABEL_LENGTH + 10))
        assertEquals(MAX_LABEL_LENGTH, state.label.length)
    }

    @Test
    fun savedLabelHasNoExtraSpaces() {
        assertEquals("Shacharit", stateAt(7).withLabel("  Shacharit ").toAlarm().label)
    }

    @Test
    fun extraRingsStayInRange() {
        assertEquals(0, stateAt(7).withExtraRings(-1).extraRings)
        assertEquals(MAX_EXTRA_RINGS, stateAt(7).withExtraRings(99).extraRings)
    }

    @Test
    fun editingKeepsTheAlarmsDetails() {
        val alarm = Alarm(
            id = 5, hour = 8, minute = 15, days = setOf(SATURDAY), label = "Shabbat",
            extraRings = 2, ringSeconds = 60, soundUri = "content://sound/1",
        )
        val state = AlarmEditorState.from(alarm)
        assertFalse(state.isNew)
        assertEquals(alarm, state.toAlarm())
    }

    @Test
    fun savingAnEditedAlarmTurnsItOn() {
        val alarm = Alarm(id = 5, hour = 8, minute = 15, enabled = false)
        assertTrue(AlarmEditorState.from(alarm).toAlarm().enabled)
    }
}
