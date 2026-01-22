package com.hadi.youfit

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class BodyMetric(
    val id: String = "",
    val date: Long = System.currentTimeMillis(),
    val weight: Double = 0.0,
    val bodyFatPercentage: Double? = null,
    val muscleMass: Double? = null,
    val waterPercentage: Double? = null,
    val visceralFat: Double? = null,
    val boneMass: Double? = null
)
