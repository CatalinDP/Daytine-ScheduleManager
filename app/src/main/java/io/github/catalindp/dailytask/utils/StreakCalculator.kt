package io.github.catalindp.dailytask.utils

import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import java.time.LocalDate

/** Streak using each task's current days; see the [ScheduleHistory] overload for real history. */
fun calculateStreak(
    tasks: List<Task>,
    completions: List<TaskCompletion>,
    today: LocalDate
): Int = calculateStreak(ScheduleHistory(tasks, emptyList()), completions, today)

/**
 * Consecutive days, ending today, on which at least one due task was completed.
 * Days with nothing due are skipped, and today not being done yet does not break the streak.
 */
fun calculateStreak(
    history: ScheduleHistory,
    completions: List<TaskCompletion>,
    today: LocalDate
): Int {
    val earliest = history.earliest ?: return 0
    val doneByDate: Map<LocalDate, Set<Long>> = completions
        .groupBy({ it.date }, { it.taskId })
        .mapValues { it.value.toSet() }

    var streak = 0
    var date = today
    while (!date.isBefore(earliest)) {
        val scheduled = history.scheduledIds(date)
        if (scheduled.isNotEmpty()) {
            val done = doneByDate[date].orEmpty().any { it in scheduled }
            if (done) streak++
            else if (date != today) break
        }
        date = date.minusDays(1)
    }
    return streak
}
