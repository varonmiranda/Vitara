package com.example.data.remote

import com.example.data.local.CulturalFoodEntity
import com.example.data.local.DailyPlanEntity
import com.example.data.local.WorkoutEntity
import com.example.domain.model.DailyPlan
import com.example.domain.model.ScheduleBlock
import com.example.domain.model.WeatherSummary
import com.example.domain.model.WorkoutDetail
import org.json.JSONArray
import org.json.JSONObject

object SupabaseJsonParser {
    fun parseDailyPlanObject(rawJson: String, fetchedAtMillis: Long = System.currentTimeMillis()): DailyPlanEntity? {
        return runCatching {
            val obj = JSONObject(rawJson)
            jsonToPlanEntity(obj, fetchedAtMillis)
        }.getOrNull()
    }

    fun parseDailyPlanList(rawJsonArray: String, fetchedAtMillis: Long = System.currentTimeMillis()): List<DailyPlanEntity> {
        return runCatching {
            val arr = JSONArray(rawJsonArray)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(jsonToPlanEntity(obj, fetchedAtMillis))
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun jsonToPlanEntity(obj: JSONObject, fetchedAtMillis: Long): DailyPlanEntity {
        val weatherRaw = obj.opt("weather_summary_json")
        val weatherStr = when (weatherRaw) {
            is JSONObject -> weatherRaw.toString()
            is String -> weatherRaw
            else -> "{}"
        }
        val blocksRaw = obj.opt("schedule_blocks_json")
        val blocksStr = when (blocksRaw) {
            is JSONArray -> blocksRaw.toString()
            is String -> blocksRaw
            else -> "[]"
        }
        val adherence = if (obj.isNull("adherence_score")) null else obj.optInt("adherence_score")
        return DailyPlanEntity(
            id = obj.getString("id"),
            userId = obj.optString("user_id", ""),
            planDate = obj.getString("plan_date"),
            weatherSummaryJson = weatherStr,
            isIndoorOverride = obj.optBoolean("is_indoor_override", false),
            scheduleBlocksJson = blocksStr,
            adherenceScore = adherence,
            fetchedAtMillis = fetchedAtMillis,
        )
    }

    fun entityToDomain(entity: DailyPlanEntity): DailyPlan {
        val weather = parseWeatherSummary(entity.weatherSummaryJson)
        val blocks = parseScheduleBlocks(entity.scheduleBlocksJson, weather.indoorOverrideReason)
        return DailyPlan(
            id = entity.id,
            userId = entity.userId,
            planDate = entity.planDate,
            weatherSummary = weather,
            isIndoorOverride = entity.isIndoorOverride,
            blocks = blocks,
            adherenceScore = entity.adherenceScore,
            fetchedAtMillis = entity.fetchedAtMillis,
        )
    }

    fun parseWeatherSummary(rawJson: String): WeatherSummary {
        return runCatching {
            val obj = JSONObject(rawJson)
            val metadata = obj.optJSONObject("schedule_metadata")
            val attribution = obj.optString("attribution").takeIf { it.isNotBlank() }
                ?: obj.optString("source").takeIf { it.isNotBlank() }
                ?: metadata?.optString("weather_attribution")?.takeIf { it.isNotBlank() }
                ?: "Weather data by Open-Meteo"
            val overrideReason = obj.optString("indoor_override_reason").takeIf { it.isNotBlank() }
                ?: obj.optString("override_reason").takeIf { it.isNotBlank() }
                ?: metadata?.optString("indoor_override_reason")?.takeIf { it.isNotBlank() }
            val temp = when {
                obj.has("temperature_c") && !obj.isNull("temperature_c") -> obj.optDouble("temperature_c")
                obj.has("temp_c") && !obj.isNull("temp_c") -> obj.optDouble("temp_c")
                else -> null
            }
            val precip = when {
                obj.has("precipitation_probability") && !obj.isNull("precipitation_probability") ->
                    obj.optInt("precipitation_probability")
                obj.has("precip_prob") && !obj.isNull("precip_prob") -> obj.optInt("precip_prob")
                else -> null
            }
            val condition = obj.optString("condition").takeIf { it.isNotBlank() }
                ?: obj.optString("summary").takeIf { it.isNotBlank() }
            WeatherSummary(
                condition = condition,
                temperatureC = temp,
                precipitationProb = precip,
                attribution = attribution,
                indoorOverrideReason = overrideReason,
                rawJson = rawJson,
            )
        }.getOrElse { WeatherSummary(rawJson = rawJson) }
    }

    fun parseScheduleBlocks(rawJson: String, fallbackWeatherReason: String?): List<ScheduleBlock> {
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val workoutObj = obj.optJSONObject("workout")
                    val workout = workoutObj?.let { w ->
                        WorkoutDetail(
                            id = w.optString("id", ""),
                            title = w.optString("title", obj.optString("title", "Workout")),
                            environment = w.optString("environment", "indoor"),
                            intensity = w.optString("intensity").takeIf { it.isNotBlank() },
                            durationMins = if (w.isNull("duration_mins")) null else w.optInt("duration_mins").takeIf { it > 0 },
                            swapPairId = w.optString("swap_pair_id").takeIf { it.isNotBlank() },
                        )
                    }
                    val kind = obj.optString("kind", "routine")
                    val localStart = obj.optString("local_start").takeIf { it.isNotBlank() }
                        ?: obj.optString("starts_at", "")
                    val localEnd = obj.optString("local_end").takeIf { it.isNotBlank() }
                        ?: obj.optString("ends_at", "")
                    val weatherReason = obj.optString("weather_reason").takeIf { it.isNotBlank() }
                        ?: if (workout != null && fallbackWeatherReason != null) fallbackWeatherReason else null

                    add(
                        ScheduleBlock(
                            id = obj.optString("id", "block_$i"),
                            kind = kind,
                            title = obj.optString("title", kind.replace('_', ' ')),
                            startsAtUtc = obj.optString("starts_at", ""),
                            endsAtUtc = obj.optString("ends_at", ""),
                            localStart = localStart,
                            localEnd = localEnd,
                            timezone = obj.optString("timezone", ""),
                            foodSlot = obj.optString("food_slot").takeIf { it.isNotBlank() },
                            workout = workout,
                            alarmSuggested = obj.optBoolean("alarm", false) ||
                                obj.optBoolean("alarm_flag", false) ||
                                kind.equals("suhoor", ignoreCase = true),
                            rationale = obj.optString("rationale").takeIf { it.isNotBlank() }
                                ?: obj.optString("notes").takeIf { it.isNotBlank() },
                            weatherReason = weatherReason,
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun parseCulturalFoodFirst(rawJsonArray: String): CulturalFoodEntity? {
        return runCatching {
            val arr = JSONArray(rawJsonArray)
            val obj = arr.optJSONObject(0) ?: return null
            CulturalFoodEntity(
                id = obj.getString("id"),
                name = obj.optString("name", obj.optString("title", "Dish")),
                heritage = obj.optString("cultural_heritage").takeIf { it.isNotBlank() }
                    ?: obj.optString("heritage").takeIf { it.isNotBlank() },
                dietaryPattern = obj.optString("dietary_pattern").takeIf { it.isNotBlank() },
                description = obj.optString("description").takeIf { it.isNotBlank() }
                    ?: obj.optString("notes").takeIf { it.isNotBlank() },
                portionSuggestion = obj.optString("portion_suggestion").takeIf { it.isNotBlank() }
                    ?: obj.optString("serving_note").takeIf { it.isNotBlank() },
            )
        }.getOrNull()
    }

    fun parseWorkoutFirst(rawJsonArray: String): WorkoutEntity? {
        return runCatching {
            val arr = JSONArray(rawJsonArray)
            val obj = arr.optJSONObject(0) ?: return null
            WorkoutEntity(
                id = obj.getString("id"),
                title = obj.optString("title", obj.optString("name", "Workout")),
                environment = obj.optString("environment").takeIf { it.isNotBlank() },
                intensity = obj.optString("intensity").takeIf { it.isNotBlank() },
                durationMins = if (obj.isNull("duration_mins")) null else obj.optInt("duration_mins").takeIf { it > 0 },
                description = obj.optString("description").takeIf { it.isNotBlank() }
                    ?: obj.optString("instructions").takeIf { it.isNotBlank() },
                swapPairId = obj.optString("swap_pair_id").takeIf { it.isNotBlank() },
            )
        }.getOrNull()
    }
}
