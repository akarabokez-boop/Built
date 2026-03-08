package com.household.tasks.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskCategory(val label: String, val emoji: String) {
    CUISINE("Cuisine", "🍳"),
    NETTOYAGE("Nettoyage", "🧹"),
    LESSIVE("Lessive", "👕"),
    COURSES("Courses", "🛒"),
    JARDINAGE("Jardinage", "🌱"),
    ENFANTS("Enfants", "👶"),
    ANIMAUX("Animaux", "🐾"),
    AUTRE("Autre", "📋")
}

enum class TaskFrequency(val label: String) {
    QUOTIDIEN("Quotidien"),
    HEBDOMADAIRE("Hebdomadaire"),
    MENSUEL("Mensuel"),
    PONCTUEL("Ponctuel")
}

enum class TaskPriority(val label: String) {
    HAUTE("Haute"),
    MOYENNE("Moyenne"),
    BASSE("Basse")
}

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
