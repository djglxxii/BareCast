package com.barecast.app.core

import com.barecast.app.domain.model.TimeFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Utility object for date and time formatting
 */
object DateTimeUtils {
    
    private val dayNameFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    private val shortDayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    private val time12Format = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val time24Format = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val hourOnly12Format = SimpleDateFormat("ha", Locale.getDefault())
    private val hourOnly24Format = SimpleDateFormat("HH:00", Locale.getDefault())
    private val relativeDateFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    /**
     * Format timestamp to time string based on user preference
     */
    fun formatTime(timestamp: Long, format: TimeFormat): String {
        val date = Date(timestamp * 1000)
        return when (format) {
            TimeFormat.HOUR_12 -> time12Format.format(date)
            TimeFormat.HOUR_24 -> time24Format.format(date)
        }
    }

    /**
     * Format timestamp to hour only (e.g., "3PM" or "15:00")
     */
    fun formatHourOnly(timestamp: Long, format: TimeFormat): String {
        val date = Date(timestamp * 1000)
        return when (format) {
            TimeFormat.HOUR_12 -> hourOnly12Format.format(date).lowercase()
            TimeFormat.HOUR_24 -> hourOnly24Format.format(date)
        }
    }

    /**
     * Get day name from timestamp
     */
    fun getDayName(timestamp: Long): String {
        val date = Date(timestamp * 1000)
        val calendar = Calendar.getInstance()
        val today = Calendar.getInstance()
        calendar.time = date
        
        return when {
            isSameDay(calendar, today) -> "Today"
            isTomorrow(calendar, today) -> "Tomorrow"
            else -> dayNameFormat.format(date)
        }
    }

    /**
     * Get short day name (e.g., "Mon", "Tue")
     */
    fun getShortDayName(timestamp: Long): String {
        val date = Date(timestamp * 1000)
        val calendar = Calendar.getInstance()
        val today = Calendar.getInstance()
        calendar.time = date
        
        return when {
            isSameDay(calendar, today) -> "Today"
            isTomorrow(calendar, today) -> "Tmrw"
            else -> shortDayFormat.format(date)
        }
    }

    /**
     * Format timestamp to date string (e.g., "Jan 15")
     */
    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp * 1000))
    }

    /**
     * Format timestamp to full date (e.g., "Monday, January 15")
     */
    fun formatFullDate(timestamp: Long): String {
        return fullDateFormat.format(Date(timestamp * 1000))
    }

    /**
     * Format timestamp to relative time (e.g., "5 min ago", "2 hours ago")
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - (timestamp * 1000)
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "$minutes min ago"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "$hours ${if (hours == 1L) "hour" else "hours"} ago"
            }
            else -> relativeDateFormat.format(Date(timestamp * 1000))
        }
    }

    /**
     * Check if two calendars represent the same day
     */
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Check if cal1 is tomorrow relative to cal2
     */
    private fun isTomorrow(cal1: Calendar, cal2: Calendar): Boolean {
        val tomorrow = Calendar.getInstance()
        tomorrow.time = cal2.time
        tomorrow.add(Calendar.DAY_OF_YEAR, 1)
        return isSameDay(cal1, tomorrow)
    }

    /**
     * Check if timestamp represents a time during the day (between sunrise and sunset)
     */
    fun isDaytime(timestamp: Long, sunrise: Long, sunset: Long): Boolean {
        return timestamp in sunrise..sunset
    }

    /**
     * Get current timestamp in seconds
     */
    fun nowSeconds(): Long = System.currentTimeMillis() / 1000
}
