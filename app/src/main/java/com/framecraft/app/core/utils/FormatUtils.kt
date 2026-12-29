package com.framecraft.app.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object FormatUtils {
    private val dateFormatThreadLocal = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.US, "%.2f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "Unknown date"
        val formatter = dateFormatThreadLocal.get() ?: SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    fun formatExposureCompensation(ev: Float): String {
        if (abs(ev) < 0.05f) return "0.0 EV"
        val sign = if (ev > 0f) "+" else ""
        return String.format(Locale.US, "%s%.1f EV", sign, ev)
    }

    fun formatZoomRatio(zoom: Float): String =
        String.format(Locale.US, "%.1f×", zoom)

    fun formatExposureTime(secondsStr: String?): String? {
        val value = secondsStr?.toDoubleOrNull() ?: return null
        if (value <= 0.0) return null
        return if (value < 1.0) {
            "1/${Math.round(1.0 / value)}s"
        } else {
            String.format(Locale.US, "%.1fs", value)
        }
    }
}
