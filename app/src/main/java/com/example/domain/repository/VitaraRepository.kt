package com.example.domain.repository

import com.example.core.network.ApiResult
import com.example.domain.model.AuthSession
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CulturalFoodItem
import com.example.domain.model.DailyPlan
import com.example.domain.model.RamadanSettings
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutCatalogItem
import kotlinx.coroutines.flow.Flow

interface VitaraRepository {
    val session: Flow<AuthSession?>
    val cachedProfile: Flow<UserProfile?>
    val cachedPlans: Flow<List<DailyPlan>>
    val isOnline: Flow<Boolean>
    val darkMode: Flow<Boolean>
    val ramadanSettings: Flow<RamadanSettings>
    val reduceMotionOverride: Flow<Boolean>

    fun observePlanByDate(planDate: String): Flow<DailyPlan?>
    fun observePlanById(planId: String): Flow<DailyPlan?>

    suspend fun setDarkMode(enabled: Boolean)
    suspend fun saveRamadanSettings(settings: RamadanSettings)

    suspend fun signIn(email: String, password: String): ApiResult<AuthSession>
    suspend fun signUp(email: String, password: String): ApiResult<SignUpOutcome>
    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String? = null): ApiResult<AuthSession>
    suspend fun signOut()

    suspend fun fetchProfile(): ApiResult<UserProfile?>
    suspend fun upsertProfile(profile: UserProfile, ramadanSettings: RamadanSettings): ApiResult<UserProfile>

    suspend fun generateDailyPlan(planDate: String? = null, ramadanSettings: RamadanSettings? = null): ApiResult<DailyPlan>
    suspend fun fetchPlanHistory(): ApiResult<List<DailyPlan>>

    suspend fun lookupCulturalFood(foodId: String): CulturalFoodItem?
    suspend fun lookupWorkout(workoutId: String): WorkoutCatalogItem?

    suspend fun searchCities(query: String): ApiResult<List<CitySearchResult>>

    suspend fun probeEdgeFunction(): ApiResult<String>
    suspend fun clearLocalCache()
}

sealed class SignUpOutcome {
    data class SignedIn(val session: AuthSession) : SignUpOutcome()
    data class NeedsEmailConfirmation(val email: String) : SignUpOutcome()
}
