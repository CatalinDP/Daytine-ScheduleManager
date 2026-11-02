package io.github.catalindp.dailytask.model

import androidx.room.Entity
import androidx.room.ForeignKey
import java.time.LocalDate

/**
 * The days a task repeats on from [validFrom] until the next entry of the same task.
 * Editing a task's days adds an entry instead of rewriting the past, so stats for
 * earlier weeks keep using the days that applied back then.
 */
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
