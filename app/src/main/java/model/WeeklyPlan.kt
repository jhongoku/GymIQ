package com.example.mygymbroapp.model

data class Exercise(
    val name: String,
    val sets: List<SetData>
)

data class DayPlan(
    val day: Int,
    val exercises: MutableList<Exercise> = mutableListOf()
)

data class WeeklyPlan(
    val days: MutableList<DayPlan> = MutableList(7) { dayIndex ->
        DayPlan(day = dayIndex)
    }
)
data class WeekEvent(
    val dayIndex: Int, // 👈 NUEVO (CLAVE)
    val type: EventType,
    val exercises: MutableList<Exercise> = mutableListOf()
)

enum class EventType {
    TRAINING,
    REST
}

data class AppConfig(
    val appName: String,
    val logoRes: Int
)