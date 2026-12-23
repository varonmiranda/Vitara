package com.example.domain.usecase

import com.example.domain.model.Chronotype
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DietaryPattern
import com.example.domain.model.MetabolicFlag
import com.example.domain.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class LiveWeatherSnapshot(
    val temperatureC: Double? = null,
    val precipitationProb: Int? = null,
    val weatherCode: Int? = null,
) {
    val conditionLabel: String
        get() = when (weatherCode) {
            0 -> "Clear sky"
            1, 2 -> "Partly cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55, 56, 57 -> "Light drizzle"
            61, 63, 65, 66, 67 -> "Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Rain showers"
            85, 86 -> "Snow showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Fair conditions"
        }

    val indoorOverrideReason: String?
        get() = when {
            precipitationProb != null && precipitationProb >= 50 ->
                "Moved movement indoors (${precipitationProb}% rain chance in forecast)."
            temperatureC != null && temperatureC >= 34.0 ->
                "Moved movement indoors due to high heat (${temperatureC.toInt()}°C)."
            temperatureC != null && temperatureC <= 2.0 ->
                "Moved movement indoors due to cold weather (${temperatureC.toInt()}°C)."
            weatherCode != null && weatherCode >= 61 ->
                "Moved movement indoors due to $conditionLabel."
            else -> null
        }
}

/**
 * Generates a real, personalized daily plan JSON payload from the user's saved
 * Supabase profile and live Open-Meteo weather when the optional server-side
 * Edge Function (`generate-daily-plan`) has not been deployed yet.
 */
object DailyPlanGenerator {

    fun buildDailyPlanPayload(
        userId: String,
        profile: UserProfile,
        planDate: String,
        weather: LiveWeatherSnapshot,
    ): JSONObject {
        val wakeMins = parseHm(profile.wakeTime, defaultMins = 8 * 60 + 30)
        val sleepMins = parseHm(profile.sleepTime, defaultMins = 23 * 60 + 15)
        val awakeSpan = ((sleepMins - wakeMins) + 1440) % 1440
        val effectiveAwake = if (awakeSpan in 600..1200) awakeSpan else 900

        val heritage = profile.culturalHeritages.firstOrNull() ?: CulturalHeritage.SOUTH_ASIAN
        val isVeg = profile.dietaryPattern == DietaryPattern.LACTO_VEGETARIAN ||
            profile.dietaryPattern == DietaryPattern.VEGAN
        val isVegan = profile.dietaryPattern == DietaryPattern.VEGAN
        val meals = mealsFor(heritage, isVeg, isVegan)

        val indoorReason = weather.indoorOverrideReason
        val isIndoor = indoorReason != null

        val blocks = JSONArray()

        val peakOffsetMins = when (profile.chronotype) {
            Chronotype.EARLY_BIRD -> 90
            Chronotype.INTERMEDIATE -> 180
            Chronotype.NIGHT_OWL -> (effectiveAwake * 0.45).toInt()
            Chronotype.NIGHT_SHIFT -> (effectiveAwake * 0.35).toInt()
        }

        if (profile.ramadanMode) {
            blocks.put(
                blockJson(
                    id = "suhoor",
                    kind = "suhoor",
                    title = "Suhoor · ${meals.breakfastTitle}",
                    startMins = 4 * 60 + 50,
                    durationMins = 35,
                    planDate = planDate,
                    timezone = profile.timezone,
                    foodSlot = "suhoor",
                    alarm = true,
                    rationale = "Pre-dawn meal timed for slow-release energy and calm hydration before the fast begins.",
                )
            )
            blocks.put(
                workoutBlockJson(
                    id = "movement_main",
                    title = if (isIndoor) "25-min Gentle Indoor Mobility" else "25-min Morning Walk",
                    startMins = wakeMins + peakOffsetMins,
                    durationMins = 25,
                    planDate = planDate,
                    timezone = profile.timezone,
                    environment = if (isIndoor) "indoor" else "outdoor",
                    intensity = "Light",
                    rationale = "Kept light while fasting, placed near your natural energy window.",
                    weatherReason = indoorReason,
                )
            )
            blocks.put(
                blockJson(
                    id = "iftar",
                    kind = "iftar",
                    title = "Iftar · ${meals.dinnerTitle}",
                    startMins = 19 * 60 + 15,
                    durationMins = 45,
                    planDate = planDate,
                    timezone = profile.timezone,
                    foodSlot = "iftar",
                    rationale = "Break your fast calmly with dates and water before enjoying your cultural dinner.",
                )
            )
        } else {
            blocks.put(
                blockJson(
                    id = "breakfast",
                    kind = "breakfast",
                    title = meals.breakfastTitle,
                    startMins = wakeMins + 45,
                    durationMins = 30,
                    planDate = planDate,
                    timezone = profile.timezone,
                    foodSlot = "breakfast",
                    rationale = "Aligned to your ${profile.wakeTime.ifBlank { "morning" }} wake time — ${meals.breakfastNote}",
                )
            )
            blocks.put(
                workoutBlockJson(
                    id = "movement_main",
                    title = if (isIndoor) "25-min Indoor Yoga & Mobility" else "30-min Energizing Outdoor Walk",
                    startMins = wakeMins + peakOffsetMins,
                    durationMins = if (isIndoor) 25 else 30,
                    planDate = planDate,
                    timezone = profile.timezone,
                    environment = if (isIndoor) "indoor" else "outdoor",
                    intensity = "Moderate",
                    rationale = "Placed during your ${profile.chronotype.displayLabel.lowercase()} energy window.",
                    weatherReason = indoorReason,
                )
            )
            blocks.put(
                blockJson(
                    id = "lunch",
                    kind = "lunch",
                    title = meals.lunchTitle,
                    startMins = wakeMins + (effectiveAwake * 0.42).toInt(),
                    durationMins = 40,
                    planDate = planDate,
                    timezone = profile.timezone,
                    foodSlot = "lunch",
                    rationale = meals.lunchNote,
                )
            )
            val hasMetabolicFlag = profile.metabolicFlags.contains(MetabolicFlag.T2D_FAMILY_HISTORY) ||
                profile.metabolicFlags.contains(MetabolicFlag.PCOS)
            blocks.put(
                workoutBlockJson(
                    id = "evening_walk",
                    title = if (isIndoor) "20-min Indoor Post-Meal Walk" else "30-min Evening Walk",
                    startMins = wakeMins + (effectiveAwake * 0.68).toInt(),
                    durationMins = if (isIndoor) 20 else 30,
                    planDate = planDate,
                    timezone = profile.timezone,
                    environment = if (isIndoor) "indoor" else "outdoor",
                    intensity = "Easy",
                    rationale = if (hasMetabolicFlag) {
                        "Gentle post-meal movement gently supports steadier evening energy (not medical advice)."
                    } else {
                        "Pairs daylight wind-down with your local weather in ${profile.city}."
                    },
                    weatherReason = indoorReason,
                )
            )
            blocks.put(
                blockJson(
                    id = "dinner",
                    kind = "dinner",
                    title = meals.dinnerTitle,
                    startMins = wakeMins + effectiveAwake - 165,
                    durationMins = 40,
                    planDate = planDate,
                    timezone = profile.timezone,
                    foodSlot = "dinner",
                    rationale = meals.dinnerNote,
                )
            )
        }

        blocks.put(
            blockJson(
                id = "wind_down",
                kind = "wind_down",
                title = "Evening Wind-Down & Hydration Check",
                startMins = wakeMins + effectiveAwake - 45,
                durationMins = 30,
                planDate = planDate,
                timezone = profile.timezone,
                rationale = "Gives you a quiet buffer before your ${profile.sleepTime.ifBlank { "night" }} sleep target.",
            )
        )

        val weatherSummary = JSONObject().apply {
            put("condition", weather.conditionLabel)
            if (weather.temperatureC != null) put("temperature_c", weather.temperatureC)
            if (weather.precipitationProb != null) put("precipitation_probability", weather.precipitationProb)
            put("attribution", "Weather data by Open-Meteo · ${profile.city}")
            if (indoorReason != null) put("indoor_override_reason", indoorReason)
        }

        return JSONObject().apply {
            put("id", UUID.randomUUID().toString())
            put("user_id", userId)
            put("plan_date", planDate)
            put("weather_summary_json", weatherSummary)
            put("is_indoor_override", isIndoor)
            put("schedule_blocks_json", blocks)
            put("adherence_score", JSONObject.NULL)
        }
    }

    private data class CulturalMealSet(
        val breakfastTitle: String,
        val breakfastNote: String,
        val lunchTitle: String,
        val lunchNote: String,
        val dinnerTitle: String,
        val dinnerNote: String,
    )

    private fun mealsFor(
        heritage: CulturalHeritage,
        isVeg: Boolean,
        isVegan: Boolean,
    ): CulturalMealSet = when (heritage) {
        CulturalHeritage.SOUTH_ASIAN -> CulturalMealSet(
            breakfastTitle = "Poha with peanuts & curry leaves",
            breakfastNote = "Light, warm flattened rice portion (1½ bowls) for gentle morning energy.",
            lunchTitle = if (isVegan) "Chana Masala, brown rice & kachumber" else "Dal Makhani, brown rice & cucumber raita",
            lunchNote = "Fiber-rich lentils balanced with household-portion grains.",
            dinnerTitle = if (isVegan) "Aloo Methi Sabzi & 2 rotis" else "Aloo Methi Sabzi, 2 rotis & dahi",
            dinnerNote = "Easy-to-digest evening sabzi paced 2.5–3 hours before sleep.",
        )
        CulturalHeritage.WEST_AFRICAN -> CulturalMealSet(
            breakfastTitle = if (isVegan) "Akara (bean cakes) & warm pap" else "Moi Moi with fresh tomatoes & fruit",
            breakfastNote = "Plant-protein rich black-eyed pea breakfast from West African kitchens.",
            lunchTitle = if (isVeg) "Jollof rice with stewed beans & plantain" else "Jollof rice, grilled fish & sautéed greens",
            lunchNote = "Balanced tomato-pepper spice base with fiber and roasted plantain.",
            dinnerTitle = if (isVeg) "Efo Riro (spinach stew) with small swallow" else "Light Egusi greens with grilled chicken",
            dinnerNote = "Warm leafy greens to close the day steadily.",
        )
        CulturalHeritage.MIDDLE_EASTERN -> CulturalMealSet(
            breakfastTitle = if (isVegan) "Ful Medames with lemon, olive oil & pita" else "Labneh, za'atar olive oil, cucumber & pita",
            breakfastNote = "Savory Mediterranean morning plate for sustained focus.",
            lunchTitle = if (isVeg) "Mujadara (lentils & rice) with fattoush" else "Grilled shawarma bowl, tabbouleh & tahini",
            lunchNote = "Lentil-based comfort meal with crisp herbs and citrus.",
            dinnerTitle = if (isVegan) "Red lentil shorba & roasted eggplant" else "Lentil shorba, grilled halloumi & herbs",
            dinnerNote = "Warm, light evening bowl ahead of wind-down.",
        )
        CulturalHeritage.LATIN_AMERICAN -> CulturalMealSet(
            breakfastTitle = if (isVegan) "Arepa with avocado & black beans" else "Gallo pinto with avocado & eggs",
            breakfastNote = "Ground-corn and bean staples supporting calm morning glucose.",
            lunchTitle = if (isVeg) "Black bean & quinoa bowl with pico de gallo" else "Pollo asado, black beans & brown rice",
            lunchNote = "Classic home plate with fresh cilantro, lime, and fiber.",
            dinnerTitle = if (isVegan) "Calabacitas & corn tortillas" else "Sopa de tortilla with avocado & lime",
            dinnerNote = "Comforting light broth to wind down the evening.",
        )
    }

    private fun blockJson(
        id: String,
        kind: String,
        title: String,
        startMins: Int,
        durationMins: Int,
        planDate: String,
        timezone: String,
        foodSlot: String? = null,
        alarm: Boolean = false,
        rationale: String,
    ): JSONObject {
        val localStart = formatHm(startMins)
        val localEnd = formatHm(startMins + durationMins)
        return JSONObject().apply {
            put("id", id)
            put("kind", kind)
            put("title", title)
            put("starts_at", "${planDate}T${localStart}:00")
            put("ends_at", "${planDate}T${localEnd}:00")
            put("local_start", localStart)
            put("local_end", localEnd)
            put("timezone", timezone)
            if (foodSlot != null) put("food_slot", foodSlot)
            put("alarm", alarm)
            put("rationale", rationale)
        }
    }

    private fun workoutBlockJson(
        id: String,
        title: String,
        startMins: Int,
        durationMins: Int,
        planDate: String,
        timezone: String,
        environment: String,
        intensity: String,
        rationale: String,
        weatherReason: String?,
    ): JSONObject {
        val obj = blockJson(
            id = id,
            kind = "workout",
            title = title,
            startMins = startMins,
            durationMins = durationMins,
            planDate = planDate,
            timezone = timezone,
            rationale = rationale,
        )
        obj.put(
            "workout",
            JSONObject().apply {
                put("id", id)
                put("title", title)
                put("environment", environment)
                put("intensity", intensity)
                put("duration_mins", durationMins)
            },
        )
        if (weatherReason != null) obj.put("weather_reason", weatherReason)
        return obj
    }

    private fun parseHm(raw: String, defaultMins: Int): Int {
        val parts = raw.trim().split(":")
        if (parts.size != 2) return defaultMins
        val h = parts[0].toIntOrNull() ?: return defaultMins
        val m = parts[1].toIntOrNull() ?: return defaultMins
        return if (h in 0..23 && m in 0..59) h * 60 + m else defaultMins
    }

    private fun formatHm(totalMins: Int): String {
        val normalized = ((totalMins % 1440) + 1440) % 1440
        return "%02d:%02d".format(normalized / 60, normalized % 60)
    }
}
