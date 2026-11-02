package io.github.catalindp.dailytask.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

/**
 * A recurring task. Deleting it only sets [deletedAt], so past stats keep counting it;
 * the days it repeats on over time are kept in [TaskSchedule].
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val startingTime: LocalTime,
    val endingTime: LocalTime,
    val repetitionDays: List<Day>,
    val createdAt: LocalDate = LocalDate.now(),
    /** First day the task no longer exists, or null while it is active. */
    val deletedAt: LocalDate? = null
)
