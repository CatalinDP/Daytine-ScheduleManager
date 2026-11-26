package io.github.catalindp.daytine.debug

import io.github.catalindp.daytine.repository.TaskReminderUseCase
import io.github.catalindp.daytine.repository.TaskRepository

object DebugSeeder {
    @Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
    suspend fun seed(repository: TaskRepository, reminders: TaskReminderUseCase) = Unit
}
