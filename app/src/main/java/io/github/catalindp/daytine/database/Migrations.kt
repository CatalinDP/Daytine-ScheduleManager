package io.github.catalindp.daytine.database

import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Version 7 is the baseline, no released build used an older schema
val ALL_MIGRATIONS: Array<Migration> = emptyArray()

// Room creates the new column, table and index. This only seeds the schedule history
class Migration7To8 : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT OR IGNORE INTO task_schedule (taskId, validFrom, days) " +
                "SELECT id, createdAt, repetitionDays FROM tasks"
        )
    }
}
