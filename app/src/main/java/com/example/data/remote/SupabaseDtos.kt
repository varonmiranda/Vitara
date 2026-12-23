package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AuthCredentialsDto(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

@JsonClass(generateAdapter = true)
data class RefreshTokenRequestDto(
    @Json(name = "refresh_token") val refreshToken: String,
)

@JsonClass(generateAdapter = true)
data class IdTokenAuthRequestDto(
    @Json(name = "provider") val provider: String = "google",
    @Json(name = "id_token") val idToken: String,
    @Json(name = "nonce") val nonce: String? = null,
)

@JsonClass(generateAdapter = true)
data class AuthUserDto(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String? = null,
)

@JsonClass(generateAdapter = true)
data class AuthResponseDto(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "expires_in") val expiresIn: Long? = null,
    @Json(name = "expires_at") val expiresAt: Long? = null,
    @Json(name = "user") val user: AuthUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileDto(
    @Json(name = "id") val id: String,
    @Json(name = "full_name") val fullName: String,
    @Json(name = "city") val city: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "timezone") val timezone: String,
    @Json(name = "cultural_heritages") val culturalHeritages: List<String>,
    @Json(name = "dietary_pattern") val dietaryPattern: String,
    @Json(name = "metabolic_flags") val metabolicFlags: List<String> = emptyList(),
    @Json(name = "ramadan_mode") val ramadanMode: Boolean,
    @Json(name = "wake_time") val wakeTime: String,
    @Json(name = "sleep_time") val sleepTime: String,
    @Json(name = "chronotype") val chronotype: String,
)

@JsonClass(generateAdapter = true)
data class OpenMeteoGeocodingResponseDto(
    @Json(name = "results") val results: List<OpenMeteoCityDto>? = null,
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCityDto(
    @Json(name = "name") val name: String,
    @Json(name = "admin1") val admin1: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "timezone") val timezone: String? = null,
)
