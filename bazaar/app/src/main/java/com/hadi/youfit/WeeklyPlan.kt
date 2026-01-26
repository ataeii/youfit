package com.hadi.youfit

data class WeeklyPlan(
    val name: String = "",
    val description: String = "",
    val targetAudience: String = "",
    val weeks: List<Week> = emptyList()
)

data class Week(
    val weekNumber: Int = 0,
    val days: List<Day> = emptyList()
)

data class Day(
    val dayNumber: Int = 0,
    val dayName: String = "",
    val workouts: List<Exercise> = emptyList()
)
