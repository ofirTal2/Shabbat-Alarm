package com.ofirtal.shabbatalarm.data.alarm

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO = "Data Access Object": the list of things we can do with the alarms table.
 * We only write the function names and the SQL; Room writes the real code while building.
 */
@Dao
interface AlarmDao {

    /** All alarms, earliest time first. A Flow: gives a new list every time an alarm changes. */
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun observeAll(): Flow<List<Alarm>>

    /** One alarm, or null if it doesn't exist (e.g. it was deleted). */
    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun getById(id: Long): Alarm?

    /** All alarms that are turned on. Used to set them again after the phone restarts. */
    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabled(): List<Alarm>

    /** Saves a new alarm. Returns the id Room gave it. */
    @Insert
    suspend fun insert(alarm: Alarm): Long

    /** Saves changes to an existing alarm (found by its id). */
    @Update
    suspend fun update(alarm: Alarm)

    @Delete
    suspend fun delete(alarm: Alarm)
}
