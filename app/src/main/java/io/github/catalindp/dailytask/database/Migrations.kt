package io.github.catalindp.dailytask.database

import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Manual migrations, registered in [AppDatabase].
 *
 * Version 7 is the baseline: no released build ever used an older schema, so there are no
 * migrations from 1–6 (an install that old would fail to open instead of losing data silently).
 *
 * Add a migration in the same change that bumps the database version and its entities,
 * and commit the exported schema (`app/schemas/.../<version>.json`) with it.
 * Prefer `@Database(autoMigrations = [...])` for additive changes such as new nullable columns.
 */
val ALL_MIGRATIONS: Array<Migration> = emptyArray()

/**
 * v7 → v8: soft delete (`tasks.deletedAt`), schedule history (`task_schedule`) and an index on
 * `task_completion.date`. Room creates the column, table and index; this seeds the history with
 * each task's current days, valid since it was created.
 */
class Migration7To8 : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT OR IGNORE INTO task_schedule (taskId, validFrom, days) " +
                "SELECT id, createdAt, repetitionDays FROM tasks"
        )
    }
}
