package io.github.catalindp.daytine.utils

import io.github.catalindp.daytine.model.Day
import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.TaskSchedule
import java.time.LocalDate

// Which tasks were due on a date, using the days and tasks of that time
class ScheduleHistory(
    private val tasks: List<Task>,
    schedules: List<TaskSchedule>,
) {
    private val schedulesByTask: Map<Long, List<TaskSchedule>> = schedules
        .groupBy { it.taskId }
        .mapValues { (_, entries) -> entries.sortedBy { it.validFrom } }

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
        // Entries are sorted, so the last one started is in effect
        return entries.lastOrNull { !it.validFrom.isAfter(date) }?.days
            ?: entries.first().days
    }
}
