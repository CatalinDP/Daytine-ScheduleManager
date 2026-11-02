package io.github.catalindp.dailytask.repository

import io.github.catalindp.dailytask.fakes.FakeReminderNotifier
import io.github.catalindp.dailytask.fakes.FakeReminderScheduler
import io.github.catalindp.dailytask.fakes.FakeTaskRepository
import io.github.catalindp.dailytask.fakes.FakeTimeProvider
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class TaskReminderUseCaseTest {

    private val today = LocalDate.of(2026, 11, 4)
    private val repository = FakeTaskRepository()
    private val scheduler = FakeReminderScheduler()
    private val notifier = FakeReminderNotifier()
    private val useCase = TaskReminderUseCase(
        repository, scheduler, notifier, FakeTimeProvider(today.atTime(12, 0))
    )

    private fun task(days: List<Day> = listOf(Day.MONDAY)) =
        Task(name = "Read", startingTime = LocalTime.of(22, 0), endingTime = LocalTime.of(22, 30),
            repetitionDays = days, createdAt = today.minusDays(30))

    @Test
    fun insertTask_schedulesAlarmWithTheNewId() = runTest {
        useCase.insertTask(task())

        assertEquals(listOf(1L), scheduler.scheduled)
    }

    @Test
    fun updateTask_cancelsAlarmAndPostedNotification_thenReschedules() = runTest {
        useCase.insertTask(task())
        val saved = repository.getTaskById(1)!!

        useCase.updateTask(saved.copy(name = "Read more"))

        assertEquals(listOf(1L), scheduler.cancelled)
        assertEquals(listOf(1L), notifier.cancelled)
        assertEquals(listOf(1L, 1L), scheduler.scheduled)
    }

    @Test
    fun updateTask_changedDays_keepsOldDaysForThePast() = runTest {
        useCase.insertTask(task(listOf(Day.MONDAY)))
        val saved = repository.getTaskById(1)!!

        useCase.updateTask(saved.copy(repetitionDays = listOf(Day.TUESDAY)))

        val schedules = repository.allSchedules.sortedBy { it.validFrom }
        assertEquals(listOf(Day.MONDAY), schedules.first().days)
        assertEquals(today, schedules.last().validFrom)
        assertEquals(listOf(Day.TUESDAY), schedules.last().days)
    }

    @Test
    fun deleteTask_softDeletes_andCancelsAlarmAndNotification() = runTest {
        useCase.insertTask(task())
        val saved = repository.getTaskById(1)!!

        useCase.deleteTask(saved)

        assertNull(repository.getTaskById(1))
        assertEquals(today, repository.allTasksIncludingDeleted.single().deletedAt)
        assertEquals(listOf(1L), scheduler.cancelled)
        assertEquals(listOf(1L), notifier.cancelled)
    }
}
