package com.household.tasks.data.models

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
