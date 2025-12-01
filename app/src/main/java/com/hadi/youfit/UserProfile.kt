package com.hadi.youfit

data class UserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val yearOfBirth: Int = 0,
    val gender: String = "",
    val weightKg: Double = 0.0,
    val heightCm: Double = 0.0,
    val country: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastWorkoutGenerated: Long = 0
) {
    // Calculate age from year of birth
    fun getAge(): Int {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return currentYear - yearOfBirth
    }
}
