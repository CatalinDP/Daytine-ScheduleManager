package io.github.catalindp.dailytask.debug

import io.github.catalindp.dailytask.repository.TaskReminderUseCase
import io.github.catalindp.dailytask.repository.TaskRepository

/** Release stand-in for the debug seeder, so sample data can never ship in a release build. */
object DebugSeeder {
    @Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
    suspend fun seed(repository: TaskRepository, reminders: TaskReminderUseCase) = Unit
}
