package com.example.domain.usecase

import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.ProfileDraft

data class ProfileValidationErrors(
    val fullName: String? = null,
    val location: String? = null,
    val culturalHeritages: String? = null,
    val dietaryPattern: String? = null,
    val sleepWake: String? = null,
    val chronotype: String? = null,
    val ramadan: String? = null,
) {
    val isValid: Boolean
        get() = fullName == null &&
            location == null &&
            culturalHeritages == null &&
            dietaryPattern == null &&
            sleepWake == null &&
            chronotype == null &&
            ramadan == null
}

class ValidateProfileUseCase(
    private val validateRamadan: ValidateRamadanUseCase = ValidateRamadanUseCase(),
) {
    operator fun invoke(draft: ProfileDraft): ProfileValidationErrors {
        return ProfileValidationErrors(
            fullName = validateFullName(draft.fullName),
            location = validateLocation(draft.city, draft.latitude, draft.longitude, draft.timezone),
            culturalHeritages = validateHeritages(draft.culturalHeritages.size),
            dietaryPattern = if (draft.dietaryPattern == null) "Choose a dietary pattern." else null,
            sleepWake = validateWakeSleep(draft.wakeTime, draft.sleepTime),
            chronotype = if (draft.chronotype == null) "Choose your chronotype." else null,
            ramadan = if (draft.ramadanMode) validateRamadan(draft.ramadanSettings) else null,
        )
    }

    fun validateFullName(name: String): String? {
        val len = name.trim().length
        return when {
            len == 0 -> "Enter your name."
            len > 200 -> "Name must be 200 characters or fewer."
            else -> null
        }
    }

    fun validateLocation(city: String, lat: Double?, lon: Double?, timezone: String): String? {
        return when {
            city.trim().isEmpty() -> "Choose a city or use your device location."
            lat == null || lat !in -90.0..90.0 -> "Latitude must be between -90 and 90."
            lon == null || lon !in -180.0..180.0 -> "Longitude must be between -180 and 180."
            timezone.trim().isEmpty() -> "IANA timezone is required (e.g. America/New_York)."
            !ScheduleTimeUtils.isValidIanaTimezone(timezone) ->
                "Enter a valid IANA timezone (e.g. America/New_York)."
            else -> null
        }
    }

    fun validateHeritages(count: Int): String? {
        return if (count !in 1..4) "Select 1 to 4 food traditions you cook or eat." else null
    }

    fun validateWakeSleep(wakeTime: String, sleepTime: String): String? {
        if (!ScheduleTimeUtils.isValidClockTime(wakeTime)) {
            return "Enter wake time in 24-hour HH:mm format (e.g. 07:00)."
        }
        if (!ScheduleTimeUtils.isValidClockTime(sleepTime)) {
            return "Enter sleep time in 24-hour HH:mm format (e.g. 23:00)."
        }
        if (wakeTime.trim() == sleepTime.trim()) {
            return "Wake time and sleep time must differ."
        }
        val awakeMinutes = ScheduleTimeUtils.computeAwakeMinutes(wakeTime, sleepTime)
            ?: return "Unable to compute awake window."
        if (awakeMinutes !in (10 * 60)..(20 * 60)) {
            val formatted = ScheduleTimeUtils.formatDurationHoursMinutes(awakeMinutes)
            return "Awake window must be between 10 and 20 hours (currently $formatted)."
        }
        return null
    }
}
