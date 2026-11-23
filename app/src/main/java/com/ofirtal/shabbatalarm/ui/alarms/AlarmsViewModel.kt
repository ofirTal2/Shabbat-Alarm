package com.ofirtal.shabbatalarm.ui.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ofirtal.shabbatalarm.alarm.ZmanShortcut
import com.ofirtal.shabbatalarm.alarm.zmanShortcuts
import com.ofirtal.shabbatalarm.data.AppDatabase
import com.ofirtal.shabbatalarm.data.SettingsRepository
import com.ofirtal.shabbatalarm.data.alarm.Alarm
import com.ofirtal.shabbatalarm.data.alarm.AlarmRepository
import com.ofirtal.shabbatalarm.data.settingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/** Prepares the alarms for the Alarms screen and handles on/off, delete and Undo. */
class AlarmsViewModel(
    private val repository: AlarmRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    /** All alarms, earliest first. null for a moment while the database is being read. */
    val alarms: StateFlow<List<Alarm>?> = repository.alarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    // The add/edit panel's data. Kept here so it survives rotating the phone.
    // null = the panel is closed.
    private val _editor = MutableStateFlow<AlarmEditorState?>(null)
    val editor: StateFlow<AlarmEditorState?> = _editor.asStateFlow()

    // The zmanim quick picks in the panel, for the saved city.
    private val _zmanShortcuts = MutableStateFlow<List<ZmanShortcut>>(emptyList())
    val zmanShortcuts: StateFlow<List<ZmanShortcut>> = _zmanShortcuts.asStateFlow()

    /** Opens the panel for a new alarm, starting at the current time. */
    fun startNewAlarm() {
        _editor.value = AlarmEditorState.newAt(LocalTime.now())
        loadZmanShortcuts()
    }

    fun startEditing(alarm: Alarm) {
        _editor.value = AlarmEditorState.from(alarm)
        loadZmanShortcuts()
    }

    private fun loadZmanShortcuts() {
        viewModelScope.launch {
            val city = settings.city.first()
            _zmanShortcuts.value = zmanShortcuts(city, Instant.now(), ZoneId.systemDefault())
        }
    }

    /** Applies a change to the panel, e.g. `{ it.withMinuteStep(1) }`. */
    fun updateEditor(change: (AlarmEditorState) -> AlarmEditorState) {
        _editor.update { current -> current?.let(change) }
    }

    /** Saves the 12h/24h choice. It applies to the whole app. */
    fun setUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch { settings.setUse24Hour(use24Hour) }
    }

    fun closeEditor() {
        _editor.value = null
    }

    /** Saves a new alarm, or the changes to an existing one, and closes the panel. */
    fun saveEditor(state: AlarmEditorState) {
        _editor.value = null
        viewModelScope.launch {
            if (state.isNew) repository.add(state.toAlarm()) else repository.update(state.toAlarm())
        }
    }

    fun setEnabled(alarm: Alarm, enabled: Boolean) {
        viewModelScope.launch { repository.setEnabled(alarm, enabled) }
    }

    fun delete(alarm: Alarm) {
        viewModelScope.launch { repository.delete(alarm) }
    }

    /** "Undo" after a delete: saves the same alarm again, with the same id. */
    fun restore(alarm: Alarm) {
        viewModelScope.launch { repository.add(alarm) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                val dao = AppDatabase.getInstance(application).alarmDao()
                AlarmsViewModel(AlarmRepository(dao), SettingsRepository(application.settingsDataStore))
            }
        }
    }
}
