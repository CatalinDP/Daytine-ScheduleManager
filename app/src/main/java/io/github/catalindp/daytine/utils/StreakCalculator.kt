package io.github.catalindp.daytine.utils

import io.github.catalindp.daytine.model.Task
import io.github.catalindp.daytine.model.TaskCompletion
import java.time.LocalDate

fun calculateStreak(
    tasks: List<Task>,
    completions: List<TaskCompletion>,
    today: LocalDate
): Int = calculateStreak(ScheduleHistory(tasks, emptyList()), completions, today)

// Days with nothing due are skipped, and an unfinished today doesn't break the streak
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
