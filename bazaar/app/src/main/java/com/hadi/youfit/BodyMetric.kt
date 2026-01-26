package com.hadi.youfit

data class BodyMetric(
    val id: String = "",
    val date: Long = System.currentTimeMillis(),
    val weight: Double? = null,
    val bodyFatPercentage: Double? = null,
    val muscleMass: Double? = null,
    val waterPercentage: Double? = null,
    val visceralFat: Double? = null,
    val boneMass: Double? = null
)
