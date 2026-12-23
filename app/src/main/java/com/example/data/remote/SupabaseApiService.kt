package com.example.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Exact Supabase contract matching github.com/akbknight/vitara:
 * - Auth: /auth/v1/signup, /auth/v1/token, /auth/v1/logout
 * - PostgREST: public.profiles, public.daily_plans, public.cultural_foods, public.workouts
 * - Edge Function: /functions/v1/generate-daily-plan
 */
interface SupabaseApiService {
    // Auth
    @POST("auth/v1/signup")
    suspend fun signUp(@Body body: AuthCredentialsDto): Response<AuthResponseDto>

    @POST("auth/v1/token")
    suspend fun signInWithPassword(
        @Query("grant_type") grantType: String = "password",
        @Body body: AuthCredentialsDto,
    ): Response<AuthResponseDto>

    @POST("auth/v1/token")
    suspend fun refreshToken(
        @Query("grant_type") grantType: String = "refresh_token",
        @Body body: RefreshTokenRequestDto,
    ): Response<AuthResponseDto>

    @POST("auth/v1/token")
    suspend fun signInWithIdToken(
        @Query("grant_type") grantType: String = "id_token",
        @Body body: IdTokenAuthRequestDto,
    ): Response<AuthResponseDto>

    @POST("auth/v1/logout")
    suspend fun signOut(): Response<Unit>

    // public.profiles
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<ProfileDto>>

    @POST("rest/v1/profiles")
    suspend fun upsertProfile(
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body profile: ProfileDto,
    ): Response<List<ProfileDto>>

    // public.daily_plans (raw JSON response body parsed cleanly for JSONB flexibility)
    @GET("rest/v1/daily_plans")
    suspend fun listDailyPlans(
        @Query("user_id") userIdFilter: String,
        @Query("order") order: String = "plan_date.desc",
        @Query("limit") limit: Int = 60,
        @Query("select") select: String = "*",
    ): Response<ResponseBody>

    @POST("rest/v1/daily_plans")
    suspend fun upsertDailyPlan(
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Query("on_conflict") onConflict: String = "user_id,plan_date",
        @Body body: RequestBody,
    ): Response<ResponseBody>

    // Edge Function: generate-daily-plan
    @POST("functions/v1/generate-daily-plan")
    suspend fun generateDailyPlan(
        @Body body: RequestBody,
    ): Response<ResponseBody>

    // Read-only catalog lookups
    @GET("rest/v1/cultural_foods")
    suspend fun getCulturalFood(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*",
    ): Response<ResponseBody>

    @GET("rest/v1/workouts")
    suspend fun getWorkout(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*",
    ): Response<ResponseBody>
}

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") query: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
    ): Response<OpenMeteoGeocodingResponseDto>
}

interface OpenMeteoForecastService {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,precipitation_probability,weather_code",
        @Query("timezone") timezone: String = "auto",
    ): Response<ResponseBody>
}
