package com.example

import com.example.core.network.ApiResult
import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.Chronotype
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DietaryPattern
import com.example.domain.model.ProfileDraft
import com.example.domain.model.RamadanCalculationMethod
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.RamadanSettings
import com.example.domain.model.SettingsFocusField
import com.example.domain.usecase.ErrorCodeMapper
import com.example.domain.usecase.ValidateProfileUseCase
import com.example.domain.usecase.ValidateRamadanUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VitaraDomainTest {

    private val validateRamadan = ValidateRamadanUseCase()
    private val validateProfile = ValidateProfileUseCase(validateRamadan)

    private fun validDraft(): ProfileDraft = ProfileDraft(
        fullName = "Amina Patel",
        city = "Toronto, Ontario, Canada",
        latitude = 43.6532,
        longitude = -79.3832,
        timezone = "America/Toronto",
        culturalHeritages = listOf(CulturalHeritage.SOUTH_ASIAN),
        dietaryPattern = DietaryPattern.LACTO_VEGETARIAN,
        wakeTime = "07:00",
        sleepTime = "23:00",
        chronotype = Chronotype.INTERMEDIATE,
    )

    @Test
    fun profileValidation_acceptsValidProfileAndOvernightSleepWindow() {
        val standard = validateProfile(validDraft())
        assertTrue(standard.isValid)

        // Night shift: wake 18:00, sleep 10:00 next day = 16h awake window
        val nightShift = validateProfile(
            validDraft().copy(
                wakeTime = "18:00",
                sleepTime = "10:00",
                chronotype = Chronotype.NIGHT_SHIFT,
            )
        )
        assertTrue(nightShift.isValid)
    }

    @Test
    fun profileValidation_rejectsSameWakeAndSleepOrWindowOutside10To20Hours() {
        val same = validateProfile(validDraft().copy(wakeTime = "07:00", sleepTime = "07:00"))
        assertNotNull(same.sleepWake)

        // 8h awake window (too short)
        val tooShort = validateProfile(validDraft().copy(wakeTime = "08:00", sleepTime = "16:00"))
        assertNotNull(tooShort.sleepWake)

        // 22h awake window (too long)
        val tooLong = validateProfile(validDraft().copy(wakeTime = "06:00", sleepTime = "04:00"))
        assertNotNull(tooLong.sleepWake)
    }

    @Test
    fun profileValidation_requiresOneToFourFoodTraditions() {
        val zero = validateProfile(validDraft().copy(culturalHeritages = emptyList()))
        assertNotNull(zero.culturalHeritages)

        val four = validateProfile(validDraft().copy(culturalHeritages = CulturalHeritage.entries))
        assertNull(four.culturalHeritages)
    }

    @Test
    fun profileValidation_rejectsInvalidNameOrCoordinatesOrTimezone() {
        assertNotNull(validateProfile(validDraft().copy(fullName = "  ")).fullName)
        assertNotNull(validateProfile(validDraft().copy(fullName = "a".repeat(201))).fullName)
        assertNotNull(validateProfile(validDraft().copy(latitude = 100.0)).location)
        assertNotNull(validateProfile(validDraft().copy(longitude = -190.0)).location)
        assertNotNull(validateProfile(validDraft().copy(timezone = "Mars/Olympus")).location)
    }

    @Test
    fun ramadanValidation_enforcesExplicitMethodOrOrderedIsoTimetable() {
        val missingMethod = validateRamadan(
            RamadanSettings(inputMode = RamadanInputMode.METHOD, calculationMethod = null)
        )
        assertNotNull(missingMethod)

        val chosenMethod = validateRamadan(
            RamadanSettings(
                inputMode = RamadanInputMode.METHOD,
                calculationMethod = RamadanCalculationMethod.NORTH_AMERICA,
            )
        )
        assertNull(chosenMethod)

        val validTimetable = validateRamadan(
            RamadanSettings(
                inputMode = RamadanInputMode.TIMETABLE,
                fajrAtIso = "2026-03-01T05:15:00-05:00",
                iftarAtIso = "2026-03-01T18:05:00-05:00",
                nextFajrAtIso = "2026-03-02T05:13:00-05:00",
            )
        )
        assertNull(validTimetable)

        val reversed = validateRamadan(
            RamadanSettings(
                inputMode = RamadanInputMode.TIMETABLE,
                fajrAtIso = "2026-03-01T18:05:00-05:00",
                iftarAtIso = "2026-03-01T05:15:00-05:00",
                nextFajrAtIso = "2026-03-02T05:13:00-05:00",
            )
        )
        assertNotNull(reversed)
    }

    @Test
    fun timeDisplay_rendersEmbeddedLocalOffsetNeverUtcConversion() {
        val start = "2026-03-01T07:45:00-05:00"
        val end = "2026-03-01T08:15:00-05:00"
        assertEquals("7:45 AM", ScheduleTimeUtils.formatIsoLocalClock(start))
        assertEquals("8:15 AM", ScheduleTimeUtils.formatIsoLocalClock(end))
        assertEquals(
            "Breakfast, 7:45 AM to 8:15 AM",
            ScheduleTimeUtils.formatBlockAccessibilityLabel("Breakfast", start, end),
        )
        // Even a +09:00 timestamp keeps 9:30 PM as wall-clock time
        assertEquals("9:30 PM", ScheduleTimeUtils.formatIsoLocalClock("2026-03-01T21:30:00+09:00"))
    }

    @Test
    fun errorCodeMapper_maps401_422Fields_and500Correctly() {
        val unauth = ErrorCodeMapper.mapHttpError(401, """{"error":{"code":"UNAUTHORIZED","message":"Expired"}}""")
        assertTrue(unauth is ApiResult.Unauthorized)

        val sleepConflict = ErrorCodeMapper.mapHttpError(
            422,
            """{"error":{"code":"RAMADAN_SLEEP_CONFLICT","message":"Suhoor overlaps sleep window."}}""",
        )
        assertTrue(sleepConflict is ApiResult.ValidationError)
        assertEquals(SettingsFocusField.RAMADAN, (sleepConflict as ApiResult.ValidationError).focusField)

        val invalidFast = ErrorCodeMapper.mapHttpError(
            422,
            """{"error":{"code":"INVALID_FASTING_WINDOW","message":"Check Fajr and Iftar."}}""",
        )
        assertEquals(SettingsFocusField.RAMADAN, (invalidFast as ApiResult.ValidationError).focusField)

        val profileReq = ErrorCodeMapper.mapHttpError(
            422,
            """{"error":{"code":"PROFILE_REQUIRED","message":"Complete onboarding first."}}""",
        )
        assertEquals(SettingsFocusField.GENERAL, (profileReq as ApiResult.ValidationError).focusField)

        val serverErr = ErrorCodeMapper.mapHttpError(
            500,
            """{"error":{"code":"INTERNAL","message":"Temporary outage"}}""",
        )
        assertTrue(serverErr is ApiResult.ServerError)
        assertFalse(serverErr is ApiResult.ValidationError)
    }
}
