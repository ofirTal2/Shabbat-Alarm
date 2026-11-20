package com.ofirtal.shabbatalarm.data.alarm

import kotlinx.coroutines.flow.Flow

/**
 * Saves and reads alarms.
 *
 * The rest of the app talks to this class, not to Room directly (like SettingsRepository).
 * Later (step 4) this is also where alarms get scheduled in Android's AlarmManager,
 * so saving an alarm and setting it in the phone always happen together.
 */
class AlarmRepository(private val dao: AlarmDao) {

    /** All alarms, earliest first. Updates by itself when anything changes. */
    val alarms: Flow<List<Alarm>> = dao.observeAll()

    suspend fun getById(id: Long): Alarm? = dao.getById(id)

    /** Saves a new alarm and returns it with its real id. */
    suspend fun add(alarm: Alarm): Alarm {
        val id = dao.insert(alarm)
        return alarm.copy(id = id)
    }

    suspend fun update(alarm: Alarm) = dao.update(alarm)

    suspend fun setEnabled(alarm: Alarm, enabled: Boolean) = dao.update(alarm.copy(enabled = enabled))

    suspend fun delete(alarm: Alarm) = dao.delete(alarm)
}
