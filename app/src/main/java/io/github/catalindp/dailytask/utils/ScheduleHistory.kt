package io.github.catalindp.dailytask.utils

import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskSchedule
import java.time.LocalDate

/**
 * Answers "which tasks were due on this date?" with the days and tasks that existed back
 * then, so editing or deleting a task today does not rewrite past stats.
 *
 * A task without schedule entries (only possible in tests or before the v8 migration ran)
 * falls back to its current [Task.repetitionDays].
 */
class ScheduleHistory(
    private val tasks: List<Task>,
    schedules: List<TaskSchedule>,
) {
    private val schedulesByTask: Map<Long, List<TaskSchedule>> = schedules
        .groupBy { it.taskId }
        .mapValues { (_, entries) -> entries.sortedBy { it.validFrom } }

    /** Creation date of the oldest task, or null when there are none. */
    val earliest: LocalDate? = tasks.minOfOrNull { it.createdAt }

    val isEmpty: Boolean get() = tasks.isEmpty()

    fun scheduledIds(date: LocalDate): Set<Long> {
        val day = date.toDay()
        return tasks
            .filter { it.existedOn(date) && day in daysOn(it, date) }
            .mapTo(mutableSetOf()) { it.id }
    }

    private fun Task.existedOn(date: LocalDate): Boolean =
        !date.isBefore(createdAt) && (deletedAt == null || date.isBefore(deletedAt))

    private fun daysOn(task: Task, date: LocalDate): List<Day> {
        val entries = schedulesByTask[task.id] ?: return task.repetitionDays
        // Entries are sorted, so the last one that already started is the one in effect
        return entries.lastOrNull { !it.validFrom.isAfter(date) }?.days
            ?: entries.first().days
    }
}
