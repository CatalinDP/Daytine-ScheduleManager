package io.github.catalindp.dailytask.viewmodel

import androidx.lifecycle.SavedStateHandle
import io.github.catalindp.dailytask.fakes.FakeReminderNotifier
import io.github.catalindp.dailytask.fakes.FakeReminderScheduler
import io.github.catalindp.dailytask.fakes.FakeTaskRepository
import io.github.catalindp.dailytask.fakes.FakeTimeProvider
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.model.Task
import io.github.catalindp.dailytask.repository.TaskReminderUseCase
import io.github.catalindp.dailytask.uistate.CreateTaskValidationError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class CreateTaskViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate.of(2026, 11, 4)
    private val repository = FakeTaskRepository()
    private val reminders = TaskReminderUseCase(
        repository, FakeReminderScheduler(), FakeReminderNotifier(), FakeTimeProvider(today.atTime(12, 0))
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        CreateTaskViewModel(repository, reminders, handle)

    private fun CreateTaskViewModel.fillValidForm() {
        open(null)
        onNameChange("  Read  ")
        onDayToggled(Day.MONDAY)
        onStartTimeChange(LocalTime.of(22, 0))
        onEndTimeChange(LocalTime.of(22, 30))
    }

    @Test
    fun save_doubleTap_insertsOnlyOnce() = runTest(dispatcher) {
        val vm = viewModel()
        vm.fillValidForm()
        var saved = 0

        vm.save(onSaved = { saved++ }, onError = {})
        vm.save(onSaved = { saved++ }, onError = {})
        advanceUntilIdle()

        assertEquals(1, repository.getAllTasksList().size)
        assertEquals(1, saved)
        assertEquals("Read", repository.getAllTasksList().single().name)
    }

    @Test
    fun save_invalidForm_reportsErrorAndSavesNothing() = runTest(dispatcher) {
        val vm = viewModel()
        vm.open(null)
        var error: CreateTaskValidationError? = null

        vm.save(onSaved = {}, onError = { error = it })
        advanceUntilIdle()

        assertEquals(CreateTaskValidationError.NAME_EMPTY, error)
        assertEquals(0, repository.getAllTasksList().size)
    }

    @Test
    fun save_failure_doesNotCallOnSaved_andAllowsRetry() = runTest(dispatcher) {
        val vm = viewModel()
        vm.fillValidForm()
        repository.failNextWrite = true
        var saved = false

        vm.save(onSaved = { saved = true }, onError = {})
        advanceUntilIdle()

        assertFalse(saved)
        assertFalse(vm.uiState.value.isSaving)
        vm.save(onSaved = { saved = true }, onError = {})
        advanceUntilIdle()
        assertEquals(1, repository.getAllTasksList().size)
    }

    @Test
    fun update_keepsCreatedAt() = runTest(dispatcher) {
        val createdAt = today.minusDays(10)
        repository.insertTask(
            Task(name = "Read", startingTime = LocalTime.of(22, 0), endingTime = LocalTime.of(22, 30),
                repetitionDays = listOf(Day.MONDAY), createdAt = createdAt)
        )
        val vm = viewModel()
        vm.open(1)
        advanceUntilIdle()

        vm.onNameChange("Read more")
        vm.save(onSaved = {}, onError = {})
        advanceUntilIdle()

        val updated = repository.getTaskById(1)!!
        assertEquals("Read more", updated.name)
        assertEquals(createdAt, updated.createdAt)
    }

    @Test
    fun formState_survivesProcessDeath() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        viewModel(handle).fillValidForm()

        val restored = viewModel(handle)
        restored.open(null)

        assertEquals("  Read  ", restored.uiState.value.taskName)
        assertEquals(setOf(Day.MONDAY), restored.uiState.value.taskRepetitionDays)
        assertEquals(LocalTime.of(22, 0), restored.uiState.value.taskStartTime)
    }
}
