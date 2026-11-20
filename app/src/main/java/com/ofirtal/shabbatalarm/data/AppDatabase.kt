package com.ofirtal.shabbatalarm.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ofirtal.shabbatalarm.data.alarm.Alarm
import com.ofirtal.shabbatalarm.data.alarm.AlarmDao
import com.ofirtal.shabbatalarm.data.alarm.Converters

/**
 * The app's database: one file on the phone ("shabbat_alarm.db") with all its tables.
 * For now there is one table: alarms.
 *
 * version = 1: if we ever change the table (e.g. add a column), we raise this number
 * and tell Room how to update old databases (a "migration"), so users don't lose alarms.
 */
@Database(entities = [Alarm::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun alarmDao(): AlarmDao

    companion object {
        // @Volatile: every thread sees the newest value (same as Java's `volatile`).
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * The one database for the whole app (a "singleton").
         * Opening a database is slow, so we open it once and share it.
         * synchronized = only one thread can create it at a time (same as Java's `synchronized`).
         */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shabbat_alarm.db",
                ).build().also { instance = it }
            }
    }
}
