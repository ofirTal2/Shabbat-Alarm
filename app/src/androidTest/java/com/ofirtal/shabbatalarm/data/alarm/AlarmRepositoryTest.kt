package com.ofirtal.shabbatalarm.data.alarm

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ofirtal.shabbatalarm.data.AppDatabase
import com.ofirtal.shabbatalarm.data.MIGRATION_1_2
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek

/**
 * Runs on the emulator ("instrumented test"), because Room needs Android's real database engine.
 * Uses an in-memory database: it lives only during the test and never touches the app's real alarms.
 */
@RunWith(AndroidJUnit4::class)
class AlarmRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: AlarmRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = AlarmRepository(database.alarmDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun startsEmpty() = runBlocking {
        assertEquals(emptyList<Alarm>(), repository.alarms.first())
    }

    @Test
    fun addedAlarmGetsAnIdAndIsSaved() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30, label = "Shacharit"))
        assertNotEquals(0L, saved.id)
        assertEquals(saved, repository.getById(saved.id))
    }

    @Test
    fun daysAreSavedAndReadBack() = runBlocking {
        val days = setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        val saved = repository.add(Alarm(hour = 7, minute = 0, days = days))
        assertEquals(days, repository.getById(saved.id)?.days)
    }

    @Test
    fun alarmsAreSortedByTime() = runBlocking {
        repository.add(Alarm(hour = 14, minute = 0))
        repository.add(Alarm(hour = 6, minute = 30))
        repository.add(Alarm(hour = 6, minute = 15))
        val times = repository.alarms.first().map { it.hour to it.minute }
        assertEquals(listOf(6 to 15, 6 to 30, 14 to 0), times)
    }

    @Test
    fun turningOffIsSaved() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30))
        repository.setEnabled(saved, false)
        assertEquals(false, repository.getById(saved.id)?.enabled)
    }

    @Test
    fun editingIsSaved() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30))
        repository.update(saved.copy(hour = 7, extraRings = 2))
        val edited = repository.getById(saved.id)
        assertEquals(7, edited?.hour)
        assertEquals(2, edited?.extraRings)
    }

    @Test
    fun deletedAlarmIsGone() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30))
        repository.delete(saved)
        assertNull(repository.getById(saved.id))
    }

    @Test
    fun ringLengthAndSoundAreSaved() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30, ringSeconds = 60, soundUri = "content://sound/1"))
        val read = repository.getById(saved.id)
        assertEquals(60, read?.ringSeconds)
        assertEquals("content://sound/1", read?.soundUri)
    }

    @Test
    fun oldDatabaseKeepsItsAlarmsAfterTheUpdate() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration_test.db"
        context.deleteDatabase(name)

        // Build a database exactly as version 1 of the app made it, with one alarm.
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            old.execSQL(
                "CREATE TABLE alarms (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, hour INTEGER NOT NULL, " +
                    "minute INTEGER NOT NULL, days INTEGER NOT NULL, label TEXT NOT NULL, " +
                    "enabled INTEGER NOT NULL, extraRings INTEGER NOT NULL)",
            )
            old.execSQL("INSERT INTO alarms VALUES (7, 6, 30, 79, 'Shacharit', 1, 2)")
            old.version = 1
        }

        val updated = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2)
            .build()
        val alarm = updated.alarmDao().getById(7)
        updated.close()
        context.deleteDatabase(name)

        assertEquals("Shacharit", alarm?.label)
        assertEquals(2, alarm?.extraRings)
        assertEquals(30, alarm?.ringSeconds)
        assertNull(alarm?.soundUri)
    }

    @Test
    fun undoBringsBackTheSameAlarm() = runBlocking {
        val saved = repository.add(Alarm(hour = 6, minute = 30, label = "Shacharit"))
        repository.delete(saved)
        val restored = repository.add(saved)
        assertEquals(saved, restored)
        assertEquals(saved, repository.getById(saved.id))
    }

    @Test
    fun onlyEnabledAlarmsAreReturnedForRescheduling() = runBlocking {
        val on = repository.add(Alarm(hour = 6, minute = 30))
        val off = repository.add(Alarm(hour = 7, minute = 0, enabled = false))
        val enabled = database.alarmDao().getEnabled()
        assertEquals(listOf(on.id), enabled.map { it.id })
        assertEquals(false, off.id in enabled.map { it.id })
    }
}
