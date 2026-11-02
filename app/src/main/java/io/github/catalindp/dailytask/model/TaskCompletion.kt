package io.github.catalindp.dailytask.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import java.time.LocalDate

@Entity(
    tableName = "task_completion",
    primaryKeys = ["taskId", "date"],
    // Stats query by date range; the primary key only helps lookups by task
    indices = [Index("date")],
    foreignKeys = [ForeignKey(
        entity = Task::class,
        parentColumns = ["id"],
        childColumns = ["taskId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class TaskCompletion(
    val taskId: Long,
    val date: LocalDate
)