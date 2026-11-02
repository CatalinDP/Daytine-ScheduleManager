package io.github.catalindp.dailytask.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.model.TaskSchedule
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL ORDER BY startingTime ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL ORDER BY startingTime ASC")
    suspend fun getAllTasksList(): List<Task>

    /** Every task ever created, deleted ones included: stats for past days still count them. */
    @Query("SELECT * FROM tasks")
    fun getAllTasksWithDeleted(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id AND deletedAt IS NULL")
    suspend fun getTaskById(id: Long): Task?

    // ABORT, not REPLACE: replacing a row would cascade-delete its completions and schedule
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Query("UPDATE tasks SET deletedAt = :date WHERE id = :id")
    suspend fun softDeleteTask(id: Long, date: LocalDate)

    // Same task and day: the latest edit wins
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: TaskSchedule)

    @Query("SELECT * FROM task_schedule")
    fun getAllSchedules(): Flow<List<TaskSchedule>>

    @Transaction
    suspend fun insertTaskWithSchedule(task: Task): Long {
        val id = insertTask(task)
        upsertSchedule(TaskSchedule(id, task.createdAt, task.repetitionDays))
        return id
    }

    /** Updates the task and, if its days changed, records them as valid from [today]. */
    @Transaction
    suspend fun updateTaskWithSchedule(task: Task, previousDays: List<Day>, today: LocalDate) {
        updateTask(task)
        if (task.repetitionDays.toSet() != previousDays.toSet()) {
            upsertSchedule(TaskSchedule(task.id, today, task.repetitionDays))
        }
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markDone(completion: TaskCompletion)

    @Query("DELETE FROM task_completion WHERE taskId = :taskId AND date = :date")
    suspend fun unmarkDone(taskId: Long, date: LocalDate)

    @Query("SELECT taskId FROM task_completion WHERE date = :date")
    fun completedIds(date: LocalDate): Flow<List<Long>>

    @Query("SELECT * FROM task_completion WHERE date BETWEEN :from AND :to")
    fun completionDates(from: LocalDate, to: LocalDate): Flow<List<TaskCompletion>>

    @Query("SELECT EXISTS(SELECT 1 FROM task_completion WHERE taskId = :taskId AND date = :date)")
    suspend fun isCompleted(taskId: Long, date: LocalDate): Boolean
}
