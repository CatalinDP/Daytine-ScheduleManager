package io.github.catalindp.daytine.repository

import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.notifications.ReminderNotifier
import io.github.catalindp.daytine.notifications.ReminderScheduler
import io.github.catalindp.daytine.utils.TimeProvider
import io.github.catalindp.daytine.utils.today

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
        notifier.cancel(task.id)
        scheduler.schedule(task)
    }

    suspend fun deleteTask(task: Task) {
        taskRepository.deleteTask(task, time.today())
        scheduler.cancel(task.id)
        notifier.cancel(task.id)
    }
}
