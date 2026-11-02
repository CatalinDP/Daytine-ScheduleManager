package io.github.catalindp.dailytask.fakes

import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.model.TaskSchedule
import io.github.catalindp.dailytask.notifications.ReminderNotifier
import io.github.catalindp.dailytask.notifications.ReminderScheduler
import io.github.catalindp.dailytask.repository.TaskRepository
import io.github.catalindp.dailytask.utils.ScheduleHistory
import io.github.catalindp.dailytask.utils.TimeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime

class FakeTimeProvider(var current: LocalDateTime) : TimeProvider {
    override fun now(): LocalDateTime = current
    override val ticks: Flow<LocalDateTime> get() = flowOf(current)
}

/** In-memory [TaskRepository] with the same soft-delete and schedule-history rules as Room. */
class FakeTaskRepository : TaskRepository {
    private val tasks = MutableStateFlow<List<Task>>(emptyList())
    private val schedules = MutableStateFlow<List<TaskSchedule>>(emptyList())
    private val completions = MutableStateFlow<Set<TaskCompletion>>(emptySet())
    var failNextWrite = false
    private var nextId = 1L

    val allTasksIncludingDeleted: List<Task> get() = tasks.value
    val allSchedules: List<TaskSchedule> get() = schedules.value

    private fun maybeFail() {
        if (failNextWrite) {
            failNextWrite = false
            throw IllegalStateException("Simulated write failure")
        }
    }

    override fun getAllTasks(): Flow<List<Task>> = tasks.map { list -> list.filter { it.deletedAt == null } }
    override suspend fun getAllTasksList(): List<Task> = tasks.value.filter { it.deletedAt == null }
    override suspend fun getTaskById(id: Long): Task? = tasks.value.firstOrNull { it.id == id && it.deletedAt == null }

    override suspend fun insertTask(task: Task): Long {
        maybeFail()
        val id = nextId++
        tasks.update { it + task.copy(id = id) }
        schedules.update { it + TaskSchedule(id, task.createdAt, task.repetitionDays) }
        return id
    }

    override suspend fun updateTask(task: Task, today: LocalDate) {
        maybeFail()
        val previous = getTaskById(task.id) ?: return
        tasks.update { list -> list.map { if (it.id == task.id) task else it } }
        if (previous.repetitionDays.toSet() != task.repetitionDays.toSet()) {
            schedules.update { list ->
                list.filterNot { it.taskId == task.id && it.validFrom == today } +
                    TaskSchedule(task.id, today, task.repetitionDays)
            }
        }
    }

    override suspend fun deleteTask(task: Task, today: LocalDate) {
        maybeFail()
        tasks.update { list -> list.map { if (it.id == task.id) it.copy(deletedAt = today) else it } }
    }

    override suspend fun setCompleted(taskId: Long, date: LocalDate, done: Boolean) {
        maybeFail()
        completions.update { if (done) it + TaskCompletion(taskId, date) else it - TaskCompletion(taskId, date) }
    }

    override fun getScheduleHistory(): Flow<ScheduleHistory> = combine(tasks, schedules, ::ScheduleHistory)
    override fun completedIds(date: LocalDate): Flow<List<Long>> =
        completions.map { set -> set.filter { it.date == date }.map { it.taskId } }

    override fun completionDates(from: LocalDate, to: LocalDate): Flow<List<TaskCompletion>> =
        completions.map { set -> set.filter { it.date in from..to } }

    override suspend fun isCompleted(taskId: Long, date: LocalDate): Boolean =
        TaskCompletion(taskId, date) in completions.value
}

class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableListOf<Long>()
    val cancelled = mutableListOf<Long>()
    override fun schedule(task: Task) { scheduled += task.id }
    override fun cancel(taskId: Long) { cancelled += taskId }
    override fun scheduleSnooze(taskId: Long, minutes: Long) = Unit
}

class FakeReminderNotifier : ReminderNotifier {
    val cancelled = mutableListOf<Long>()
    override fun show(task: Task, silent: Boolean) = Unit
    override fun showStandUp() = Unit
    override fun cancel(taskId: Long) { cancelled += taskId }
}
