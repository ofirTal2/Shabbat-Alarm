package com.ofirtal.shabbatalarm.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ofirtal.shabbatalarm.data.alarm.Alarm
import com.ofirtal.shabbatalarm.data.alarm.AlarmDao
import com.ofirtal.shabbatalarm.data.alarm.Converters

/** Version 2 adds each alarm's ring length and sound. Existing alarms keep all their data. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN ringSeconds INTEGER NOT NULL DEFAULT 30")
        db.execSQL("ALTER TABLE alarms ADD COLUMN soundUri TEXT")
    }
}

/**
 * The app's database: one file on the phone ("shabbat_alarm.db") with all its tables.
 * For now there is one table: alarms.
 *
 * When we change the table (e.g. add a column), we raise the version number
 * and tell Room how to update old databases (a "migration"), so users don't lose alarms.
 */
@Database(entities = [Alarm::class], version = 2, exportSchema = false)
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
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
