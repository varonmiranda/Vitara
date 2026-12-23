package com.example.domain.model

enum class CulturalHeritage(val apiValue: String, val displayLabel: String) {
    SOUTH_ASIAN("south_asian", "South Asian"),
    WEST_AFRICAN("west_african", "West African"),
    MIDDLE_EASTERN("middle_eastern", "Middle Eastern"),
    LATIN_AMERICAN("latin_american", "Latin American");

    companion object {
        fun fromApi(value: String): CulturalHeritage? = entries.firstOrNull { it.apiValue == value }
    }
}

enum class DietaryPattern(val apiValue: String, val displayLabel: String, val note: String) {
    LACTO_VEGETARIAN("lacto_vegetarian", "Lacto-vegetarian", "Includes dairy; no meat, fish, or eggs"),
    VEGAN("vegan", "Vegan", "Plant-based meals only"),
    EGGETARIAN("eggetarian", "Eggetarian", "Vegetarian plus eggs"),
    HALAL("halal", "Halal", "Halal-compatible proteins and ingredients"),
    OMNIVORE("omnivore", "Omnivore", "No specific dietary exclusion");

    companion object {
        fun fromApi(value: String?): DietaryPattern? = entries.firstOrNull { it.apiValue == value }
    }
}

enum class MetabolicFlag(val apiValue: String, val displayLabel: String, val note: String) {
    T2D_FAMILY_HISTORY(
        "t2d_family_history",
        "Type 2 diabetes family history",
        "Optional context to gently prioritize post-meal walks",
    ),
    PCOS(
        "pcos",
        "PCOS",
        "Optional context for steadier meal timing and recovery pacing",
    );

    companion object {
        fun fromApi(value: String): MetabolicFlag? = entries.firstOrNull { it.apiValue == value }
    }
}

enum class Chronotype(val apiValue: String, val displayLabel: String, val subtitle: String) {
    EARLY_BIRD("early_bird", "Early bird", "Energy peaks earlier in the morning"),
    INTERMEDIATE("intermediate", "Intermediate", "Steady rhythm across mid-day"),
    NIGHT_OWL("night_owl", "Night owl", "Focus builds later in the day"),
    NIGHT_SHIFT("night_shift", "Night shift", "Overnight active window");

    companion object {
        fun fromApi(value: String?): Chronotype? = entries.firstOrNull { it.apiValue == value }
    }
}

enum class RamadanCalculationMethod(val apiValue: String, val displayLabel: String) {
    MUSLIM_WORLD_LEAGUE("MuslimWorldLeague", "Muslim World League"),
    EGYPTIAN("Egyptian", "Egyptian General Authority"),
    KARACHI("Karachi", "University of Islamic Sciences, Karachi"),
    UMM_AL_QURA("UmmAlQura", "Umm Al-Qura University, Makkah"),
    DUBAI("Dubai", "Dubai"),
    MOONSIGHTING_COMMITTEE("MoonsightingCommittee", "Moonsighting Committee"),
    NORTH_AMERICA("NorthAmerica", "ISNA (North America)"),
    KUWAIT("Kuwait", "Kuwait"),
    QATAR("Qatar", "Qatar"),
    SINGAPORE("Singapore", "Singapore"),
    TEHRAN("Tehran", "Tehran"),
    TURKEY("Turkey", "Diyanet (Turkey)");

    companion object {
        fun fromApi(value: String?): RamadanCalculationMethod? =
            entries.firstOrNull { it.apiValue == value }
    }
}

enum class RamadanInputMode {
    METHOD,
    TIMETABLE,
}

data class RamadanSettings(
    val inputMode: RamadanInputMode = RamadanInputMode.METHOD,
    val calculationMethod: RamadanCalculationMethod? = null,
    val fajrAtIso: String = "",
    val iftarAtIso: String = "",
    val nextFajrAtIso: String = "",
)

enum class SettingsFocusField(val label: String) {
    GENERAL("Settings"),
    FULL_NAME("Name"),
    LOCATION("Location"),
    FOOD_TRADITIONS("Food traditions"),
    DIETARY_PATTERN("Dietary pattern"),
    SLEEP_WAKE("Wake & sleep times"),
    CHRONOTYPE("Chronotype"),
    METABOLIC_CONTEXT("Optional metabolic context"),
    RAMADAN("Ramadan settings"),
}

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val expiresAtEpochSec: Long,
)

data class CitySearchResult(
    val city: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
) {
    val displayLabel: String
        get() = listOf(city, region, country).filter { it.isNotBlank() }.joinToString(", ")
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val culturalHeritages: List<CulturalHeritage>,
    val dietaryPattern: DietaryPattern,
    val metabolicFlags: List<MetabolicFlag>,
    val ramadanMode: Boolean,
    val wakeTime: String,
    val sleepTime: String,
    val chronotype: Chronotype,
)

data class WorkoutDetail(
    val id: String,
    val title: String,
    val environment: String,
    val intensity: String?,
    val durationMins: Int?,
    val swapPairId: String?,
)

data class ScheduleBlock(
    val id: String,
    val kind: String,
    val title: String,
    val startsAtUtc: String,
    val endsAtUtc: String,
    val localStart: String,
    val localEnd: String,
    val timezone: String,
    val foodSlot: String? = null,
    val workout: WorkoutDetail? = null,
    val alarmSuggested: Boolean = false,
    val rationale: String? = null,
    val weatherReason: String? = null,
)

data class WeatherSummary(
    val condition: String? = null,
    val temperatureC: Double? = null,
    val precipitationProb: Int? = null,
    val attribution: String = "Weather data by Open-Meteo",
    val indoorOverrideReason: String? = null,
    val rawJson: String = "{}",
)

data class DailyPlan(
    val id: String,
    val userId: String,
    val planDate: String,
    val weatherSummary: WeatherSummary,
    val isIndoorOverride: Boolean,
    val blocks: List<ScheduleBlock>,
    val adherenceScore: Int?,
    val fetchedAtMillis: Long,
)

data class CulturalFoodItem(
    val id: String,
    val name: String,
    val heritage: String?,
    val dietaryPattern: String?,
    val description: String?,
    val portionSuggestion: String?,
)

data class WorkoutCatalogItem(
    val id: String,
    val title: String,
    val environment: String?,
    val intensity: String?,
    val durationMins: Int?,
    val description: String?,
    val swapPairId: String?,
)

data class ProfileDraft(
    val fullName: String = "",
    val city: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String = "",
    val culturalHeritages: List<CulturalHeritage> = emptyList(),
    val dietaryPattern: DietaryPattern? = null,
    val metabolicFlags: List<MetabolicFlag> = emptyList(),
    val ramadanMode: Boolean = false,
    val ramadanSettings: RamadanSettings = RamadanSettings(),
    val wakeTime: String = "",
    val sleepTime: String = "",
    val chronotype: Chronotype? = null,
) {
    fun toUserProfile(userId: String): UserProfile = UserProfile(
        id = userId,
        fullName = fullName.trim(),
        city = city.trim(),
        latitude = requireNotNull(latitude),
        longitude = requireNotNull(longitude),
        timezone = timezone.trim(),
        culturalHeritages = culturalHeritages,
        dietaryPattern = requireNotNull(dietaryPattern),
        metabolicFlags = metabolicFlags,
        ramadanMode = ramadanMode,
        wakeTime = wakeTime.trim(),
        sleepTime = sleepTime.trim(),
        chronotype = requireNotNull(chronotype),
    )

    companion object {
        fun fromProfile(profile: UserProfile, ramadanSettings: RamadanSettings): ProfileDraft = ProfileDraft(
            fullName = profile.fullName,
            city = profile.city,
            latitude = profile.latitude,
            longitude = profile.longitude,
            timezone = profile.timezone,
            culturalHeritages = profile.culturalHeritages,
            dietaryPattern = profile.dietaryPattern,
            metabolicFlags = profile.metabolicFlags,
            ramadanMode = profile.ramadanMode,
            ramadanSettings = ramadanSettings,
            wakeTime = profile.wakeTime,
            sleepTime = profile.sleepTime,
            chronotype = profile.chronotype,
        )
    }
}
