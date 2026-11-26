package io.github.catalindp.daytine.repository

import io.github.catalindp.daytine.utils.calculateStreak
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class DayProgress(val date: LocalDate, val ratio: Float?)

@OptIn(ExperimentalCoroutinesApi::class)
class TaskStatsUseCase(private val repository: TaskRepository) {

    fun completedIds(date: LocalDate): Flow<Set<Long>> =
        repository.completedIds(date).map { it.toSet() }

    fun week(today: LocalDate, firstDayOfWeek: DayOfWeek): Flow<List<DayProgress>> {
        val start = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val dates = (0L..6L).map(start::plusDays)
        return combine(
            repository.getScheduleHistory(),
            repository.completionDates(dates.first(), dates.last())
        ) { history, completions ->
            dates.map { date ->
                if (date.isAfter(today)) return@map DayProgress(date, null)
                val due = history.scheduledIds(date)
                val ratio = if (due.isEmpty()) null
                else completions.count { it.date == date && it.taskId in due }.toFloat() / due.size
                DayProgress(date, ratio)
            }
        }.flowOn(Dispatchers.Default)
    }

    fun streak(today: LocalDate): Flow<Int> =
        repository.getScheduleHistory().flatMapLatest { history ->
            val from = history.earliest ?: return@flatMapLatest flowOf(0)
            repository.completionDates(from, today).map { calculateStreak(history, it, today) }
        }.flowOn(Dispatchers.Default)
}
