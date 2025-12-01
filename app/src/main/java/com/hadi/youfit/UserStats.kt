package com.hadi.youfit

data class UserStats(
    val name: String,
    val gender: String,
    val age: Int,
    val weightKg: Double,
    val heightCm: Double,
    val country: String,
    val primaryGoal: String,
    val daysPerWeek: Int,
    val sessionDuration: String,
    val experience: String,
    val trainingDuration: String,
    val equipment: List<String>,
    val location: String,
    val injuries: String,
    val focusAreas: List<String>,
    val timeOfDay: String,
    val sleepHours: String,
    val exercisePreference: String,
    val additionalInfo: String = ""  // Optional field, max 140 characters
)
