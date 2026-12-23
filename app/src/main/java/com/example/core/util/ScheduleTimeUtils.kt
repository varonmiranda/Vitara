package com.example.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API-24 safe schedule time formatting & validation helpers.
 * Always renders the wall-clock time embedded in `local_start` / `local_end`
 * without converting UTC instants into device-local time.
 */
object ScheduleTimeUtils {
    private val clockRegex = Regex("""^([01]\d|2[0-3]):([0-5]\d)$""")
    private val isoLocalTimeRegex = Regex(
        """^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2})(?:\.\d+)?)?(Z|[+-]\d{2}:?\d{2})?$"""
    )

    fun isValidClockTime(value: String): Boolean = clockRegex.matches(value.trim())

    fun parseClockMinutes(hhMm: String): Int? {
        val match = clockRegex.matchEntire(hhMm.trim()) ?: return null
        val hour = match.groupValues[1].toInt()
        val minute = match.groupValues[2].toInt()
        return hour * 60 + minute
    }

    /**
     * Computes awake window duration in minutes.
     * If sleep_time is earlier than wake_time, sleep is treated as next day.
     */
    fun computeAwakeMinutes(wakeTime: String, sleepTime: String): Int? {
        val wake = parseClockMinutes(wakeTime) ?: return null
        val sleep = parseClockMinutes(sleepTime) ?: return null
        if (wake == sleep) return 0
        return if (sleep > wake) sleep - wake else (24 * 60 - wake) + sleep
    }

    fun formatDurationHoursMinutes(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    /**
     * Extracts wall-clock hours/minutes straight from a zoned ISO string (`local_start`/`local_end`)
     * so UTC offsets are never mis-rendered as device time.
     */
    fun formatIsoLocalClock(isoWithOffset: String): String {
        val trimmed = isoWithOffset.trim()
        val match = isoLocalTimeRegex.matchEntire(trimmed) ?: return trimmed
        val hour24 = match.groupValues[4].toInt()
        val minute = match.groupValues[5].toInt()
        val period = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun formatIsoLocalDate(isoWithOffset: String): String {
        val match = isoLocalTimeRegex.matchEntire(isoWithOffset.trim()) ?: return isoWithOffset
        return "${match.groupValues[1]}-${match.groupValues[2]}-${match.groupValues[3]}"
    }

    fun formatBlockTimeRange(localStart: String, localEnd: String): String {
        return "${formatIsoLocalClock(localStart)} – ${formatIsoLocalClock(localEnd)}"
    }

    fun formatBlockAccessibilityLabel(title: String, localStart: String, localEnd: String): String {
        return "$title, ${formatIsoLocalClock(localStart)} to ${formatIsoLocalClock(localEnd)}"
    }

    fun isValidIsoDateTime(value: String): Boolean {
        val trimmed = value.trim()
        val match = isoLocalTimeRegex.matchEntire(trimmed) ?: return false
        val month = match.groupValues[2].toInt()
        val day = match.groupValues[3].toInt()
        val hour = match.groupValues[4].toInt()
        val minute = match.groupValues[5].toInt()
        return month in 1..12 && day in 1..31 && hour in 0..23 && minute in 0..59
    }

    /**
     * Parses ISO-8601 datetime with offset (or Z) into epoch milliseconds.
     */
    fun parseIsoToEpochMillis(iso: String): Long? {
        val match = isoLocalTimeRegex.matchEntire(iso.trim()) ?: return null
        val year = match.groupValues[1].toInt()
        val month = match.groupValues[2].toInt()
        val day = match.groupValues[3].toInt()
        val hour = match.groupValues[4].toInt()
        val minute = match.groupValues[5].toInt()
        val second = match.groupValues[6].takeIf { it.isNotEmpty() }?.toInt() ?: 0
        val offsetRaw = match.groupValues[7]
        val tz = when {
            offsetRaw.isEmpty() || offsetRaw == "Z" -> TimeZone.getTimeZone("UTC")
            else -> {
                val normalized = if (offsetRaw.contains(":")) offsetRaw else {
                    offsetRaw.substring(0, 3) + ":" + offsetRaw.substring(3)
                }
                TimeZone.getTimeZone("GMT$normalized")
            }
        }
        val cal = Calendar.getInstance(tz).apply {
            isLenient = false
            clear()
            set(year, month - 1, day, hour, minute, second)
        }
        return runCatching { cal.timeInMillis }.getOrNull()
    }

    fun dateInTimezone(ianaTimezone: String, dayOffset: Int = 0): String {
        val tz = resolveValidTimeZone(ianaTimezone) ?: TimeZone.getDefault()
        val cal = Calendar.getInstance(tz).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
        return fmt.format(cal.time)
    }

    fun isValidIanaTimezone(value: String): Boolean {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return false
        return TimeZone.getAvailableIDs().contains(trimmed)
    }

    private fun resolveValidTimeZone(id: String): TimeZone? {
        return if (isValidIanaTimezone(id)) TimeZone.getTimeZone(id.trim()) else null
    }

    fun formatFriendlyDate(planDate: String): String {
        val parts = planDate.split("-")
        if (parts.size != 3) return planDate
        val year = parts[0].toIntOrNull() ?: return planDate
        val month = parts[1].toIntOrNull() ?: return planDate
        val day = parts[2].toIntOrNull() ?: return planDate
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day)
        }
        return SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(cal.time)
    }

    fun formatLocalClockInput(hour24: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour24.coerceIn(0, 23), minute.coerceIn(0, 59))
    }
}
