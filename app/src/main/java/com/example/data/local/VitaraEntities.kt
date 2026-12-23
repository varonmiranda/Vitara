package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Chronotype
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DietaryPattern
import com.example.domain.model.MetabolicFlag
import com.example.domain.model.UserProfile

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val culturalHeritagesCsv: String,
    val dietaryPattern: String,
    val metabolicFlagsCsv: String,
    val ramadanMode: Boolean,
    val wakeTime: String,
    val sleepTime: String,
    val chronotype: String,
    val updatedAtMillis: Long,
) {
    fun toDomain(): UserProfile = UserProfile(
        id = id,
        fullName = fullName,
        city = city,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        culturalHeritages = culturalHeritagesCsv.split(",")
            .mapNotNull { CulturalHeritage.fromApi(it.trim()) },
        dietaryPattern = DietaryPattern.fromApi(dietaryPattern) ?: DietaryPattern.OMNIVORE,
        metabolicFlags = metabolicFlagsCsv.split(",")
            .mapNotNull { MetabolicFlag.fromApi(it.trim()) },
        ramadanMode = ramadanMode,
        wakeTime = wakeTime,
        sleepTime = sleepTime,
        chronotype = Chronotype.fromApi(chronotype) ?: Chronotype.INTERMEDIATE,
    )

    companion object {
        fun fromDomain(profile: UserProfile): ProfileEntity = ProfileEntity(
            id = profile.id,
            fullName = profile.fullName,
            city = profile.city,
            latitude = profile.latitude,
            longitude = profile.longitude,
            timezone = profile.timezone,
            culturalHeritagesCsv = profile.culturalHeritages.joinToString(",") { it.apiValue },
            dietaryPattern = profile.dietaryPattern.apiValue,
            metabolicFlagsCsv = profile.metabolicFlags.joinToString(",") { it.apiValue },
            ramadanMode = profile.ramadanMode,
            wakeTime = profile.wakeTime,
            sleepTime = profile.sleepTime,
            chronotype = profile.chronotype.apiValue,
            updatedAtMillis = System.currentTimeMillis(),
        )
    }
}

@Entity(tableName = "daily_plans")
data class DailyPlanEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val planDate: String,
    val weatherSummaryJson: String,
    val isIndoorOverride: Boolean,
    val scheduleBlocksJson: String,
    val adherenceScore: Int?,
    val fetchedAtMillis: Long,
)

@Entity(tableName = "cultural_foods")
data class CulturalFoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val heritage: String?,
    val dietaryPattern: String?,
    val description: String?,
    val portionSuggestion: String?,
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val environment: String?,
    val intensity: String?,
    val durationMins: Int?,
    val description: String?,
    val swapPairId: String?,
)
