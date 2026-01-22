package com.hadi.youfit

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserStats(
    val name: String = "",
    val gender: String = "",
    val age: Int = 0,
    val weightKg: Double = 0.0,
    val heightCm: Double = 0.0,
    val country: String = "",
    val primaryGoal: String = "",
    val daysPerWeek: Int = 0,
    val sessionDuration: String = "",
    val experience: String = "",
    val trainingDuration: String = "",
    val equipment: List<String> = emptyList(),
    val location: String = "",
    val injuries: String = "",
    val focusAreas: List<String> = emptyList(),
    val timeOfDay: String = "",
    val sleepHours: String = "",
    val exercisePreference: String = "",
    val additionalInfo: String = ""
)
