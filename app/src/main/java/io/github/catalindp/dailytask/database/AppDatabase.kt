package io.github.catalindp.dailytask.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.catalindp.dailytask.dao.TaskDao
import io.github.catalindp.dailytask.dao.UserDao
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.model.TaskSchedule
import io.github.catalindp.dailytask.model.User

@Database(
    entities = [Task::class, User::class, TaskCompletion::class, TaskSchedule::class],
    version = 8,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 7, to = 8, spec = Migration7To8::class)]
)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                val newInstance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_tasks.db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                instance = newInstance
                newInstance
            }
        }
    }
}
