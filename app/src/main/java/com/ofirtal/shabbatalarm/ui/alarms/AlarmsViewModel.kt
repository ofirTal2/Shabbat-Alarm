package com.ofirtal.shabbatalarm.ui.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ofirtal.shabbatalarm.data.AppDatabase
import com.ofirtal.shabbatalarm.data.alarm.Alarm
import com.ofirtal.shabbatalarm.data.alarm.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Prepares the alarms for the Alarms screen and handles on/off, delete and Undo. */
class AlarmsViewModel(private val repository: AlarmRepository) : ViewModel() {

    /** All alarms, earliest first. null for a moment while the database is being read. */
    val alarms: StateFlow<List<Alarm>?> = repository.alarms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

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
                AlarmsViewModel(AlarmRepository(dao))
            }
        }
    }
}
