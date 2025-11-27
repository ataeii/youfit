package com.hadi.youfit

data class Exercise(
    val name: String,
    val description: String,
    val videoUrl: String,
    val sets: Int,
    val reps: String, // String to allow ranges like "10-12" or "Failure"
    val restSeconds: Int,
    val commonMistakes: List<String>,
    val injuryWarnings: List<String>
)
