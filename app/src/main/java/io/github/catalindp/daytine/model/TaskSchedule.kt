package io.github.catalindp.daytine.model

import androidx.room.Entity
import androidx.room.ForeignKey
import java.time.LocalDate

// Days a task repeats on from validFrom until the next entry of the same task
@Entity(
    tableName = "task_schedule",
    primaryKeys = ["taskId", "validFrom"],
    foreignKeys = [ForeignKey(
        entity = Task::class,
        parentColumns = ["id"],
        childColumns = ["taskId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class TaskSchedule(
    val taskId: Long,
    val validFrom: LocalDate,
    val days: List<Day>
)
