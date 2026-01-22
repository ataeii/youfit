package com.hadi.youfit

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Exercise(
    val name: String = "",
    val nameEn: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val sets: Int = 0,
    val reps: String = "",
    val restSeconds: Int = 0,
    val commonMistakes: List<String> = emptyList(),
    val injuryWarnings: List<String> = emptyList()
)
