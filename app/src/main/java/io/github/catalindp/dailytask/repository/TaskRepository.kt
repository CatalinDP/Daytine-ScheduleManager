package io.github.catalindp.dailytask.repository

import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.utils.ScheduleHistory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TaskRepository {
    /** Active tasks; deleted ones are left out. */
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getAllTasksList(): List<Task>
    suspend fun getTaskById(id: Long): Task?
    suspend fun insertTask(task: Task): Long

    /** Saves [task]; a change of days only applies from [today] on, past stats keep the old ones. */
    suspend fun updateTask(task: Task, today: LocalDate)

    /** Soft delete: the task disappears from [today] on but still counts for earlier days. */
    suspend fun deleteTask(task: Task, today: LocalDate)
    suspend fun setCompleted(taskId: Long, date: LocalDate, done: Boolean)

    /** Every task ever created with the days it repeated on over time, for stats. */
    fun getScheduleHistory(): Flow<ScheduleHistory>
    fun completedIds(date: LocalDate): Flow<List<Long>>
    fun completionDates(from: LocalDate, to: LocalDate): Flow<List<TaskCompletion>>
    suspend fun isCompleted(taskId: Long, date: LocalDate): Boolean
}
