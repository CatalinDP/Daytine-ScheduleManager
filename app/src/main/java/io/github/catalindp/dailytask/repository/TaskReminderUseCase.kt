package io.github.catalindp.dailytask.repository

import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.notifications.ReminderNotifier
import io.github.catalindp.dailytask.notifications.ReminderScheduler
import io.github.catalindp.dailytask.utils.TimeProvider
import io.github.catalindp.dailytask.utils.today

/** Keeps tasks, their alarms and any posted notification in sync. */
class TaskReminderUseCase(
    private val taskRepository: TaskRepository,
    private val scheduler: ReminderScheduler,
    private val notifier: ReminderNotifier,
    private val time: TimeProvider,
) {

    suspend fun insertTask(task: Task) {
        val id = taskRepository.insertTask(task)
        scheduler.schedule(task.copy(id = id))
    }

    suspend fun updateTask(task: Task) {
        taskRepository.updateTask(task, time.today())
        scheduler.cancel(task.id)
        // A notification already posted would show the old name/time and act on stale data
        notifier.cancel(task.id)
        scheduler.schedule(task)
    }

    suspend fun deleteTask(task: Task) {
        taskRepository.deleteTask(task, time.today())
        scheduler.cancel(task.id)
        notifier.cancel(task.id)
    }
}
