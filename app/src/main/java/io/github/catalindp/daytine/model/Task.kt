package io.github.catalindp.daytine.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val startingTime: LocalTime,
    val endingTime: LocalTime,
    val repetitionDays: List<Day>,
    val createdAt: LocalDate = LocalDate.now(),
    // First day the task no longer exists, null while active
    val deletedAt: LocalDate? = null
)
