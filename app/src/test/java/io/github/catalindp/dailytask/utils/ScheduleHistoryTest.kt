package io.github.catalindp.dailytask.utils

import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.model.TaskCompletion
import io.github.catalindp.dailytask.model.TaskSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ScheduleHistoryTest {

    // 2026-10-26 is a Monday
    private val monday = LocalDate.of(2026, 10, 26)

    private fun task(id: Long, days: List<Day>, createdAt: LocalDate, deletedAt: LocalDate? = null) =
        Task(id, "Task $id", LocalTime.of(9, 0), LocalTime.of(10, 0), days, createdAt, deletedAt)

    @Test
    fun editedDays_onlyApplyFromTheEditOn() {
        val edited = task(1, listOf(Day.TUESDAY), createdAt = monday.minusWeeks(2))
        val history = ScheduleHistory(
            listOf(edited),
            listOf(
                TaskSchedule(1, monday.minusWeeks(2), listOf(Day.MONDAY)),
                TaskSchedule(1, monday, listOf(Day.TUESDAY)),
            )
        )

        assertEquals(setOf(1L), history.scheduledIds(monday.minusWeeks(1)))
        assertTrue(history.scheduledIds(monday.minusWeeks(1).plusDays(1)).isEmpty())
        assertTrue(history.scheduledIds(monday).isEmpty())
        assertEquals(setOf(1L), history.scheduledIds(monday.plusDays(1)))
    }

    @Test
    fun deletedTask_countsBeforeDeletion_notFromItOn() {
        val history = ScheduleHistory(
            listOf(task(1, Day.entries, createdAt = monday.minusDays(7), deletedAt = monday)),
            emptyList()
        )

        assertEquals(setOf(1L), history.scheduledIds(monday.minusDays(1)))
        assertTrue(history.scheduledIds(monday).isEmpty())
    }

    @Test
    fun streak_survivesDeletingTheTaskThatBuiltIt() {
        val deleted = task(1, Day.entries, createdAt = monday.minusDays(3), deletedAt = monday)
        val active = task(2, Day.entries, createdAt = monday)
        val completions = listOf(
            TaskCompletion(1, monday.minusDays(3)),
            TaskCompletion(1, monday.minusDays(2)),
            TaskCompletion(1, monday.minusDays(1)),
            TaskCompletion(2, monday),
        )

        val streak = calculateStreak(ScheduleHistory(listOf(deleted, active), emptyList()), completions, monday)

        assertEquals(4, streak)
    }

    @Test
    fun streak_crossesYearBoundary_andIsNotCappedAtAYear() {
        val start = LocalDate.of(2024, 12, 1)
        val today = LocalDate.of(2026, 1, 2)
        val daily = task(1, Day.entries, createdAt = start)
        val completions = generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(today) }
            .map { TaskCompletion(1, it) }
            .toList()

        val streak = calculateStreak(listOf(daily), completions, today)

        assertEquals(completions.size, streak)
    }
}
