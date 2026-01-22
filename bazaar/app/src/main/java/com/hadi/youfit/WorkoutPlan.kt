package com.hadi.youfit

data class WorkoutPlan(
    val name: String,
    val description: String,
    val exercises: List<Exercise>,
    val targetAudience: String // e.g., "High Muscle, Low Fat"
)
