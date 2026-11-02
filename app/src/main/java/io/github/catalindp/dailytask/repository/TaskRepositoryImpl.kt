package io.github.catalindp.dailytask.repository

import timber.log.Timber
import io.github.catalindp.dailytask.dao.TaskDao
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.utils.ScheduleHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class TaskRepositoryImpl(
    private val dao: TaskDao,
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> {
        return dao.getAllTasks()
    }

    override suspend fun getAllTasksList(): List<Task> {
        return dao.getAllTasksList()
    }

    override suspend fun getTaskById(id: Long): Task? {
        return dao.getTaskById(id)
    }

    override suspend fun insertTask(task: Task): Long {
        return dao.insertTaskWithSchedule(task)
    }

    override suspend fun updateTask(task: Task, today: LocalDate) {
        val previous = dao.getTaskById(task.id) ?: return
        dao.updateTaskWithSchedule(task, previous.repetitionDays, today)
    }

    override suspend fun deleteTask(task: Task, today: LocalDate) {
        dao.softDeleteTask(task.id, today)
    }

    override fun getScheduleHistory(): Flow<ScheduleHistory> =
        combine(dao.getAllTasksWithDeleted(), dao.getAllSchedules(), ::ScheduleHistory)

    override fun completedIds(date: LocalDate): Flow<List<Long>> {
        return dao.completedIds(date)
    }

    override fun completionDates(
        from: LocalDate,
        to: LocalDate
    ): Flow<List<TaskCompletion>> {
        return dao.completionDates(from, to)
    }

    override suspend fun isCompleted(taskId: Long, date: LocalDate): Boolean {
        return dao.isCompleted(taskId, date)
    }

    override suspend fun setCompleted(taskId: Long, date: LocalDate, done: Boolean) {
        Timber.d("setCompleted: $taskId, $date, $done")
        if (done) dao.markDone(TaskCompletion(taskId, date))
        else dao.unmarkDone(taskId, date)
    }

}
