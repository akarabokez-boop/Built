package com.household.tasks.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.AUTRE,
    val frequency: TaskFrequency = TaskFrequency.HEBDOMADAIRE,
    val priority: TaskPriority = TaskPriority.MOYENNE,
    val estimatedMinutes: Int = 30
)
