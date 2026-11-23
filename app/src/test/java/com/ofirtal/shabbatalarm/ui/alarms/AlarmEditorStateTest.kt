package com.ofirtal.shabbatalarm.ui.alarms

import com.ofirtal.shabbatalarm.data.alarm.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY

class AlarmEditorStateTest {

    @Test
    fun newAlarmStartsWithTheAgreedDefaults() {
        val state = AlarmEditorState()
        assertTrue(state.isNew)
        assertEquals(7, state.hour)
        assertEquals(0, state.minute)
        assertTrue(state.days.isEmpty())
        assertEquals(1, state.extraRings)
    }

    @Test
    fun tappingADayTwiceSelectsThenUnselectsIt() {
        val selected = AlarmEditorState().withDayToggled(SUNDAY)
        assertTrue(SUNDAY in selected.days)
        assertFalse(SUNDAY in selected.withDayToggled(SUNDAY).days)
    }

    @Test
    fun labelIsLimitedInLength() {
        val state = AlarmEditorState().withLabel("x".repeat(MAX_LABEL_LENGTH + 10))
        assertEquals(MAX_LABEL_LENGTH, state.label.length)
    }

    @Test
    fun savedLabelHasNoExtraSpaces() {
        assertEquals("Shacharit", AlarmEditorState().withLabel("  Shacharit ").toAlarm().label)
    }

    @Test
    fun extraRingsStayInRange() {
        assertEquals(0, AlarmEditorState().withExtraRings(-1).extraRings)
        assertEquals(MAX_EXTRA_RINGS, AlarmEditorState().withExtraRings(99).extraRings)
    }

    @Test
    fun editingKeepsTheAlarmsDetails() {
        val alarm = Alarm(id = 5, hour = 8, minute = 15, days = setOf(SATURDAY), label = "Shabbat", extraRings = 2)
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
