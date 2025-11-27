package com.hadi.youfit

data class WeeklyPlan(
    val name: String,
    val description: String,
    val targetAudience: String,
    val weeks: List<Week>
)

data class Week(
    val weekNumber: Int,
    val days: List<Day>
)

data class Day(
    val dayNumber: Int,
    val dayName: String,  // e.g., "روز ۱"
    val workouts: List<Exercise>
)
