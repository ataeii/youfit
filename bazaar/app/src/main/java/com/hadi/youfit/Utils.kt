package com.hadi.youfit

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextDirection

/**
 * Utility functions for YouFit app.
 */
object Utils {
    // Right-to-Left Mark
    const val RLM = "\u200F"
    // Left-to-Right Mark
    const val LRM = "\u200E"

    /**
     * Wraps text in RLM characters to enforce RTL context.
     * Useful for strings starting with English words or digits in an RTL layout.
     */
    fun formatRtl(text: String): String {
        return "$RLM$text$RLM"
    }

    /**
     * Formats a mixed string (Farsi + English/Digits) to display correctly in RTL.
     * Specifically handles cases like "Name (English Name)" or "10 Reps".
     */
    fun formatMixedText(text: String): String {
        // If text is empty, return empty
        if (text.isEmpty()) return ""
        
        // Wrap in RLM to ensure the base direction is RTL
        return "$RLM$text$RLM"
    }

    /**
     * Converts English digits to Persian digits.
     */
    fun toPersianDigits(text: String): String {
        return text
            .replace("0", "۰")
            .replace("1", "۱")
            .replace("2", "۲")
            .replace("3", "۳")
            .replace("4", "۴")
            .replace("5", "۵")
            .replace("6", "۶")
            .replace("7", "۷")
            .replace("8", "۸")
            .replace("9", "۹")
    }
}
