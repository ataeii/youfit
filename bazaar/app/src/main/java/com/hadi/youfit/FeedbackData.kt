package com.hadi.youfit

data class FeedbackData(
    val feedbackId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val feedbackText: String = "",
    val rating: Int = 0,  // 1-5 stars
    val category: String = "",  // "باگ", "درخواست ویژگی", "عمومی"
    val timestamp: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0",
    val deviceInfo: String = ""
)
