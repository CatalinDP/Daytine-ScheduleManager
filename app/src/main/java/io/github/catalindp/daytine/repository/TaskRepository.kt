package io.github.catalindp.daytine.repository

import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.TaskCompletion
import io.github.catalindp.daytine.utils.ScheduleHistory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getAllTasksList(): List<Task>
    suspend fun getTaskById(id: Long): Task?
    suspend fun insertTask(task: Task): Long

    suspend fun updateTask(task: Task, today: LocalDate)

    suspend fun deleteTask(task: Task, today: LocalDate)
    suspend fun setCompleted(taskId: Long, date: LocalDate, done: Boolean)

    fun getScheduleHistory(): Flow<ScheduleHistory>
    fun completedIds(date: LocalDate): Flow<List<Long>>
    fun completionDates(from: LocalDate, to: LocalDate): Flow<List<TaskCompletion>>
    suspend fun isCompleted(taskId: Long, date: LocalDate): Boolean
}
