package io.github.catalindp.daytine.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalTime

@Entity(tableName = "users")
data class User(
    // Always 1, so upsert replaces the row
    @PrimaryKey(autoGenerate = true)
    val id: Int = 1,
    val name: String? = null,
    val startingTime: LocalTime? = null
)
