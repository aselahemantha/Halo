package com.nebulatech.halo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AlarmEntity::class, AlarmHistoryEntity::class, SavedPlaceEntity::class],
    version = 8,
    exportSchema = true
)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun alarmHistoryDao(): AlarmHistoryDao
    abstract fun savedPlaceDao(): SavedPlaceDao

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alarms ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE alarms ADD COLUMN isRecurring INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alarms ADD COLUMN headphonesOnly INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alarms ADD COLUMN gradualVolume INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alarms ADD COLUMN vibrationEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE alarms ADD COLUMN vibrationPattern TEXT NOT NULL DEFAULT 'DEFAULT'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN volumeLevel INTEGER NOT NULL DEFAULT 100")

                db.execSQL("ALTER TABLE alarm_history ADD COLUMN triggerType TEXT NOT NULL DEFAULT 'ENTER'")
                db.execSQL("ALTER TABLE alarm_history ADD COLUMN radius REAL NOT NULL DEFAULT 800.0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_places` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `latitude` REAL NOT NULL,
                        `longitude` REAL NOT NULL,
                        `category` TEXT NOT NULL,
                        `createdDate` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_7_8
        )
    }
}
