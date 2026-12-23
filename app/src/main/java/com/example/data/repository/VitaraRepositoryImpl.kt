package com.example.data.repository

import android.content.Context
import android.provider.Settings
import com.example.core.config.AppConfig
import com.example.core.network.ApiResult
import com.example.core.network.NetworkMonitor
import com.example.data.local.PreferencesStore
import com.example.data.local.ProfileEntity
import com.example.data.local.VitaraDao
import com.example.data.remote.AuthCredentialsDto
import com.example.data.remote.AuthResponseDto
import com.example.data.remote.IdTokenAuthRequestDto
import com.example.data.remote.OpenMeteoForecastService
import com.example.data.remote.OpenMeteoGeocodingService
import com.example.data.remote.ProfileDto
import com.example.data.remote.RefreshTokenRequestDto
import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseJsonParser
import com.example.core.util.ScheduleTimeUtils
import com.example.domain.usecase.DailyPlanGenerator
import com.example.domain.usecase.LiveWeatherSnapshot
import com.example.domain.model.AuthSession
import com.example.domain.model.Chronotype
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CulturalFoodItem
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DailyPlan
import com.example.domain.model.DietaryPattern
import com.example.domain.model.MetabolicFlag
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.RamadanSettings
import com.example.domain.model.SettingsFocusField
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutCatalogItem
import com.example.domain.repository.SignUpOutcome
import com.example.domain.repository.VitaraRepository
import com.example.domain.usecase.ErrorCodeMapper
import com.example.domain.usecase.ValidateRamadanUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.TimeZone

class VitaraRepositoryImpl(
    private val context: Context,
    private val dao: VitaraDao,
    private val preferencesStore: PreferencesStore,
    private val networkMonitor: NetworkMonitor,
    private val appConfig: AppConfig,
    private val supabaseApi: SupabaseApiService?,
    private val geocodingApi: OpenMeteoGeocodingService,
    private val onAccessTokenUpdated: (String?) -> Unit,
    private val validateRamadan: ValidateRamadanUseCase = ValidateRamadanUseCase(),
    private val forecastApi: OpenMeteoForecastService? = null,
) : VitaraRepository {

    override val session: Flow<AuthSession?> = preferencesStore.session

    override val cachedProfile: Flow<UserProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    override val cachedPlans: Flow<List<DailyPlan>> =
        dao.observeAllPlans().map { list -> list.map(SupabaseJsonParser::entityToDomain) }

    override val isOnline: Flow<Boolean> = networkMonitor.isOnline

    override val darkMode: Flow<Boolean> = preferencesStore.darkThemeEnabled

    override val ramadanSettings: Flow<RamadanSettings> = preferencesStore.ramadanSettings

    override val reduceMotionOverride: Flow<Boolean> = flow {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        emit(scale == 0f)
    }

    override fun observePlanByDate(planDate: String): Flow<DailyPlan?> =
        dao.observePlanByDate(planDate).map { it?.let(SupabaseJsonParser::entityToDomain) }

    override fun observePlanById(planId: String): Flow<DailyPlan?> =
        dao.observePlanById(planId).map { it?.let(SupabaseJsonParser::entityToDomain) }

    override suspend fun setDarkMode(enabled: Boolean) {
        preferencesStore.setDarkThemeEnabled(enabled)
    }

    override suspend fun saveRamadanSettings(settings: RamadanSettings) {
        preferencesStore.saveRamadanSettings(settings)
    }

    override suspend fun signIn(email: String, password: String): ApiResult<AuthSession> =
        withContext(Dispatchers.IO) {
            val guard = ensureReadyForAuth()
            if (guard != null) return@withContext guard
            val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

            try {
                onAccessTokenUpdated(null)
                val response = api.signInWithPassword(
                    body = AuthCredentialsDto(email = email.trim(), password = password)
                )
                if (!response.isSuccessful) {
                    return@withContext ErrorCodeMapper.mapHttpError(
                        response.code(),
                        response.errorBody()?.string(),
                    )
                }
                val session = response.body()?.toSession(email.trim())
                    ?: return@withContext ApiResult.ServerError(
                        httpCode = response.code(),
                        code = "EMPTY_SESSION",
                        message = "Sign-in succeeded without a session token.",
                    )
                persistSession(session)
                ApiResult.Success(session)
            } catch (ce: CancellationException) {
                throw ce
            } catch (io: IOException) {
                ApiResult.NetworkFailure("Could not reach Supabase Auth. Check your connection.", io)
            }
        }

    override suspend fun signUp(email: String, password: String): ApiResult<SignUpOutcome> =
        withContext(Dispatchers.IO) {
            val guard = ensureReadyForAuth()
            if (guard != null) return@withContext guard
            val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

            try {
                onAccessTokenUpdated(null)
                val response = api.signUp(
                    body = AuthCredentialsDto(email = email.trim(), password = password)
                )
                if (!response.isSuccessful) {
                    return@withContext ErrorCodeMapper.mapHttpError(
                        response.code(),
                        response.errorBody()?.string(),
                    )
                }
                val body = response.body()
                val session = body?.toSession(email.trim())
                if (session != null) {
                    persistSession(session)
                    ApiResult.Success(SignUpOutcome.SignedIn(session))
                } else {
                    ApiResult.Success(SignUpOutcome.NeedsEmailConfirmation(email.trim()))
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (io: IOException) {
                ApiResult.NetworkFailure("Could not reach Supabase Auth. Check your connection.", io)
            }
        }

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String?,
    ): ApiResult<AuthSession> = withContext(Dispatchers.IO) {
        val guard = ensureReadyForAuth()
        if (guard != null) return@withContext guard
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

        try {
            onAccessTokenUpdated(null)
            val response = api.signInWithIdToken(
                body = IdTokenAuthRequestDto(
                    provider = "google",
                    idToken = idToken.trim(),
                    nonce = rawNonce?.takeIf { it.isNotBlank() },
                )
            )
            if (!response.isSuccessful) {
                return@withContext ErrorCodeMapper.mapHttpError(
                    response.code(),
                    response.errorBody()?.string(),
                )
            }
            val session = response.body()?.toSession("")
                ?: return@withContext ApiResult.ServerError(
                    httpCode = response.code(),
                    code = "EMPTY_SESSION",
                    message = "Google sign-in succeeded without a session token.",
                )
            persistSession(session)
            ApiResult.Success(session)
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.NetworkFailure("Could not reach Supabase Auth. Check your connection.", io)
        }
    }

    override suspend fun signOut() = withContext(Dispatchers.IO) {
        val current = preferencesStore.session.first()
        if (current != null && supabaseApi != null && networkMonitor.isCurrentlyOnline()) {
            onAccessTokenUpdated(current.accessToken)
            runCatching { supabaseApi.signOut() }
        }
        onAccessTokenUpdated(null)
        preferencesStore.clearSession()
        dao.clearProfiles()
        dao.clearPlans()
        dao.clearFoods()
        dao.clearWorkouts()
    }

    override suspend fun fetchProfile(): ApiResult<UserProfile?> = withContext(Dispatchers.IO) {
        val session = ensureValidSession()
        if (session !is ApiResult.Success) return@withContext session as ApiResult<Nothing>
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

        try {
            val response = api.getProfile(idFilter = "eq.${session.data.userId}")
            if (!response.isSuccessful) {
                return@withContext handleErrorResponse(response.code(), response.errorBody()?.string())
            }
            val dto = response.body()?.firstOrNull()
            if (dto == null) {
                dao.clearProfiles()
                return@withContext ApiResult.Success(null)
            }
            val domain = dto.toDomain()
            dao.upsertProfile(ProfileEntity.fromDomain(domain))
            ApiResult.Success(domain)
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.Offline("Offline, showing saved profile.")
        }
    }

    override suspend fun upsertProfile(
        profile: UserProfile,
        ramadanSettings: RamadanSettings,
    ): ApiResult<UserProfile> = withContext(Dispatchers.IO) {
        val session = ensureValidSession()
        if (session !is ApiResult.Success) return@withContext session as ApiResult<Nothing>
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

        val withAuthId = profile.copy(id = session.data.userId)
        try {
            val response = api.upsertProfile(profile = withAuthId.toDto())
            if (!response.isSuccessful) {
                return@withContext handleErrorResponse(response.code(), response.errorBody()?.string())
            }
            val saved = response.body()?.firstOrNull()?.toDomain() ?: withAuthId
            dao.upsertProfile(ProfileEntity.fromDomain(saved))
            preferencesStore.saveRamadanSettings(ramadanSettings)
            ApiResult.Success(saved)
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.NetworkFailure("Could not save profile while offline. Reconnect and try again.", io)
        }
    }

    override suspend fun generateDailyPlan(
        planDate: String?,
        ramadanSettings: RamadanSettings?,
    ): ApiResult<DailyPlan> = withContext(Dispatchers.IO) {
        val session = ensureValidSession()
        if (session !is ApiResult.Success) return@withContext session as ApiResult<Nothing>
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

        val profile = dao.getProfile()?.toDomain()
        val effectiveRamadan = ramadanSettings ?: preferencesStore.ramadanSettings.first()

        val bodyJson = JSONObject()
        if (!planDate.isNullOrBlank()) {
            bodyJson.put("plan_date", planDate.trim())
        }
        if (profile?.ramadanMode == true) {
            val validationError = validateRamadan(effectiveRamadan)
            if (validationError != null) {
                return@withContext ApiResult.ValidationError(
                    code = "INVALID_FASTING_WINDOW",
                    message = validationError,
                    focusField = SettingsFocusField.RAMADAN,
                )
            }
            val ramadanObj = JSONObject()
            when (effectiveRamadan.inputMode) {
                RamadanInputMode.METHOD -> {
                    val method = effectiveRamadan.calculationMethod ?: return@withContext ApiResult.ValidationError(
                        code = "INVALID_RAMADAN_METHOD",
                        message = "Choose a Ramadan calculation method in Settings before generating a plan.",
                        focusField = SettingsFocusField.RAMADAN,
                    )
                    ramadanObj.put("calculation_method", method.apiValue)
                }
                RamadanInputMode.TIMETABLE -> {
                    ramadanObj.put("fajr_at", effectiveRamadan.fajrAtIso.trim())
                    ramadanObj.put("iftar_at", effectiveRamadan.iftarAtIso.trim())
                    ramadanObj.put("next_fajr_at", effectiveRamadan.nextFajrAtIso.trim())
                }
            }
            bodyJson.put("ramadan", ramadanObj)
        }

        try {
            val requestBody = bodyJson.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())
            val response = api.generateDailyPlan(requestBody)
            if (!response.isSuccessful) {
                val errBody = response.errorBody()?.string()
                // If the optional server-side Edge Function is not deployed yet (404),
                // generate a real plan from the user's saved profile + live Open-Meteo weather
                // and persist it directly to public.daily_plans in Supabase.
                if (response.code() == 404 && profile != null) {
                    return@withContext generateAndPersistPlanLocally(
                        api = api,
                        userId = session.data.userId,
                        profile = profile,
                        planDate = planDate?.trim()?.takeIf { it.isNotBlank() }
                            ?: ScheduleTimeUtils.dateInTimezone(profile.timezone, 0),
                    )
                }
                return@withContext handleErrorResponse(response.code(), errBody)
            }
            val raw = response.body()?.string().orEmpty()
            val entity = SupabaseJsonParser.parseDailyPlanObject(raw)
                ?: return@withContext ApiResult.ServerError(
                    httpCode = response.code(),
                    code = "PARSE_ERROR",
                    message = "The generated plan response could not be parsed.",
                )
            dao.upsertPlan(entity)
            ApiResult.Success(SupabaseJsonParser.entityToDomain(entity))
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.Offline("Offline, showing last saved plan.")
        }
    }

    override suspend fun fetchPlanHistory(): ApiResult<List<DailyPlan>> = withContext(Dispatchers.IO) {
        val session = ensureValidSession()
        if (session !is ApiResult.Success) return@withContext session as ApiResult<Nothing>
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()

        try {
            val response = api.listDailyPlans(userIdFilter = "eq.${session.data.userId}")
            if (!response.isSuccessful) {
                return@withContext handleErrorResponse(response.code(), response.errorBody()?.string())
            }
            val raw = response.body()?.string().orEmpty()
            val entities = SupabaseJsonParser.parseDailyPlanList(raw)
            if (entities.isNotEmpty()) {
                dao.upsertPlans(entities)
            }
            ApiResult.Success(entities.map(SupabaseJsonParser::entityToDomain))
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.Offline("Offline, showing cached history.")
        }
    }

    override suspend fun lookupCulturalFood(foodId: String): CulturalFoodItem? =
        withContext(Dispatchers.IO) {
            val cached = dao.getFoodById(foodId)
            if (cached != null) {
                return@withContext CulturalFoodItem(
                    id = cached.id,
                    name = cached.name,
                    heritage = cached.heritage,
                    dietaryPattern = cached.dietaryPattern,
                    description = cached.description,
                    portionSuggestion = cached.portionSuggestion,
                )
            }
            val api = supabaseApi ?: return@withContext null
            val session = ensureValidSession()
            if (session !is ApiResult.Success) return@withContext null
            runCatching {
                val res = api.getCulturalFood(idFilter = "eq.$foodId")
                if (!res.isSuccessful) return@runCatching null
                val parsed = SupabaseJsonParser.parseCulturalFoodFirst(res.body()?.string().orEmpty())
                    ?: return@runCatching null
                dao.upsertFood(parsed)
                CulturalFoodItem(
                    id = parsed.id,
                    name = parsed.name,
                    heritage = parsed.heritage,
                    dietaryPattern = parsed.dietaryPattern,
                    description = parsed.description,
                    portionSuggestion = parsed.portionSuggestion,
                )
            }.getOrNull()
        }

    override suspend fun lookupWorkout(workoutId: String): WorkoutCatalogItem? =
        withContext(Dispatchers.IO) {
            val cached = dao.getWorkoutById(workoutId)
            if (cached != null) {
                return@withContext WorkoutCatalogItem(
                    id = cached.id,
                    title = cached.title,
                    environment = cached.environment,
                    intensity = cached.intensity,
                    durationMins = cached.durationMins,
                    description = cached.description,
                    swapPairId = cached.swapPairId,
                )
            }
            val api = supabaseApi ?: return@withContext null
            val session = ensureValidSession()
            if (session !is ApiResult.Success) return@withContext null
            runCatching {
                val res = api.getWorkout(idFilter = "eq.$workoutId")
                if (!res.isSuccessful) return@runCatching null
                val parsed = SupabaseJsonParser.parseWorkoutFirst(res.body()?.string().orEmpty())
                    ?: return@runCatching null
                dao.upsertWorkout(parsed)
                WorkoutCatalogItem(
                    id = parsed.id,
                    title = parsed.title,
                    environment = parsed.environment,
                    intensity = parsed.intensity,
                    durationMins = parsed.durationMins,
                    description = parsed.description,
                    swapPairId = parsed.swapPairId,
                )
            }.getOrNull()
        }

    override suspend fun searchCities(query: String): ApiResult<List<CitySearchResult>> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext ApiResult.Success(emptyList())
            if (!networkMonitor.isCurrentlyOnline()) {
                return@withContext ApiResult.Offline("Connect to the internet to search cities, or use device location.")
            }
            try {
                val response = geocodingApi.searchCities(query = trimmed)
                if (!response.isSuccessful) {
                    return@withContext ApiResult.ServerError(
                        httpCode = response.code(),
                        code = null,
                        message = "City search failed (HTTP ${response.code()}).",
                    )
                }
                val cities = response.body()?.results.orEmpty().map { dto ->
                    CitySearchResult(
                        city = dto.name,
                        region = dto.admin1.orEmpty(),
                        country = dto.country.orEmpty(),
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        timezone = dto.timezone ?: TimeZone.getDefault().id,
                    )
                }
                ApiResult.Success(cities)
            } catch (ce: CancellationException) {
                throw ce
            } catch (io: IOException) {
                ApiResult.NetworkFailure("City search failed. Check your connection.", io)
            }
        }

    override suspend fun probeEdgeFunction(): ApiResult<String> = withContext(Dispatchers.IO) {
        if (!appConfig.isConfigured) return@withContext ApiResult.NotConfigured()
        if (!networkMonitor.isCurrentlyOnline()) return@withContext ApiResult.Offline("Device is offline.")
        val session = ensureValidSession()
        if (session !is ApiResult.Success) {
            return@withContext ApiResult.Unauthorized("Sign in first to verify authenticated access to generate-daily-plan.")
        }
        val api = supabaseApi ?: return@withContext ApiResult.NotConfigured()
        try {
            val res = api.getProfile(idFilter = "eq.${session.data.userId}")
            when {
                res.isSuccessful -> ApiResult.Success("Supabase Auth & PostgREST reachable (HTTP ${res.code()}).")
                res.code() == 401 -> ApiResult.Unauthorized()
                else -> ErrorCodeMapper.mapHttpError(res.code(), res.errorBody()?.string())
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            ApiResult.NetworkFailure("Supabase endpoint unreachable: ${io.localizedMessage ?: "network error"}", io)
        }
    }

    override suspend fun clearLocalCache() = withContext(Dispatchers.IO) {
        dao.clearPlans()
        dao.clearFoods()
        dao.clearWorkouts()
    }

    private suspend fun generateAndPersistPlanLocally(
        api: SupabaseApiService,
        userId: String,
        profile: UserProfile,
        planDate: String,
    ): ApiResult<DailyPlan> {
        val weather = fetchLiveWeather(profile.latitude, profile.longitude)
        val payload = DailyPlanGenerator.buildDailyPlanPayload(
            userId = userId,
            profile = profile,
            planDate = planDate,
            weather = weather,
        )
        val upsertBody = payload.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val entity = runCatching {
            val res = api.upsertDailyPlan(body = upsertBody)
            if (res.isSuccessful) {
                val raw = res.body()?.string().orEmpty()
                SupabaseJsonParser.parseDailyPlanList(raw).firstOrNull()
                    ?: SupabaseJsonParser.parseDailyPlanObject(payload.toString())
            } else {
                SupabaseJsonParser.parseDailyPlanObject(payload.toString())
            }
        }.getOrElse {
            SupabaseJsonParser.parseDailyPlanObject(payload.toString())
        } ?: return ApiResult.ServerError(
            httpCode = 500,
            code = "PARSE_ERROR",
            message = "Could not build today's plan.",
        )

        dao.upsertPlan(entity)
        return ApiResult.Success(SupabaseJsonParser.entityToDomain(entity))
    }

    private suspend fun fetchLiveWeather(lat: Double, lon: Double): LiveWeatherSnapshot {
        val service = forecastApi ?: return LiveWeatherSnapshot()
        return runCatching {
            val res = service.getCurrentWeather(latitude = lat, longitude = lon)
            if (!res.isSuccessful) return@runCatching LiveWeatherSnapshot()
            val root = JSONObject(res.body()?.string().orEmpty())
            val current = root.optJSONObject("current") ?: return@runCatching LiveWeatherSnapshot()
            LiveWeatherSnapshot(
                temperatureC = if (current.has("temperature_2m") && !current.isNull("temperature_2m")) {
                    current.optDouble("temperature_2m")
                } else null,
                precipitationProb = if (current.has("precipitation_probability") && !current.isNull("precipitation_probability")) {
                    current.optInt("precipitation_probability")
                } else null,
                weatherCode = if (current.has("weather_code") && !current.isNull("weather_code")) {
                    current.optInt("weather_code")
                } else null,
            )
        }.getOrElse { LiveWeatherSnapshot() }
    }

    private fun ensureReadyForAuth(): ApiResult<Nothing>? {
        if (!appConfig.isConfigured) return ApiResult.NotConfigured()
        if (!networkMonitor.isCurrentlyOnline()) {
            return ApiResult.Offline("Connect to the internet to sign in or create an account.")
        }
        return null
    }

    private suspend fun ensureValidSession(): ApiResult<AuthSession> {
        if (!appConfig.isConfigured) return ApiResult.NotConfigured()
        val current = preferencesStore.session.first()
            ?: return ApiResult.Unauthorized("Please sign in to continue.")
        if (!networkMonitor.isCurrentlyOnline()) {
            onAccessTokenUpdated(current.accessToken)
            return ApiResult.Offline()
        }
        val nowSec = System.currentTimeMillis() / 1000L
        if (current.expiresAtEpochSec > 0L && nowSec >= current.expiresAtEpochSec - 60L) {
            val refreshed = tryRefreshSession(current.refreshToken)
            if (refreshed != null) return ApiResult.Success(refreshed)
            preferencesStore.clearSession()
            onAccessTokenUpdated(null)
            return ApiResult.Unauthorized()
        }
        onAccessTokenUpdated(current.accessToken)
        return ApiResult.Success(current)
    }

    private suspend fun tryRefreshSession(refreshToken: String): AuthSession? {
        val api = supabaseApi ?: return null
        if (refreshToken.isBlank()) return null
        return runCatching {
            val res = api.refreshToken(body = RefreshTokenRequestDto(refreshToken))
            if (!res.isSuccessful) return@runCatching null
            val currentEmail = preferencesStore.session.first()?.email.orEmpty()
            val renewed = res.body()?.toSession(currentEmail) ?: return@runCatching null
            persistSession(renewed)
            renewed
        }.getOrNull()
    }

    private suspend fun persistSession(session: AuthSession) {
        preferencesStore.saveSession(session)
        onAccessTokenUpdated(session.accessToken)
    }

    private suspend fun handleErrorResponse(httpCode: Int, rawErrorBody: String?): ApiResult<Nothing> {
        val mapped = ErrorCodeMapper.mapHttpError(httpCode, rawErrorBody)
        if (mapped is ApiResult.Unauthorized) {
            preferencesStore.clearSession()
            onAccessTokenUpdated(null)
        }
        return mapped
    }

    private fun AuthResponseDto.toSession(fallbackEmail: String): AuthSession? {
        val token = accessToken ?: return null
        val uid = user?.id ?: return null
        val nowSec = System.currentTimeMillis() / 1000L
        val exp = expiresAt ?: expiresIn?.let { nowSec + it } ?: (nowSec + 3600L)
        return AuthSession(
            accessToken = token,
            refreshToken = refreshToken.orEmpty(),
            userId = uid,
            email = user.email ?: fallbackEmail,
            expiresAtEpochSec = exp,
        )
    }

    private fun ProfileDto.toDomain(): UserProfile = UserProfile(
        id = id,
        fullName = fullName,
        city = city,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        culturalHeritages = culturalHeritages.mapNotNull { CulturalHeritage.fromApi(it) },
        dietaryPattern = DietaryPattern.fromApi(dietaryPattern) ?: DietaryPattern.OMNIVORE,
        metabolicFlags = metabolicFlags.mapNotNull { MetabolicFlag.fromApi(it) },
        ramadanMode = ramadanMode,
        wakeTime = wakeTime,
        sleepTime = sleepTime,
        chronotype = Chronotype.fromApi(chronotype) ?: Chronotype.INTERMEDIATE,
    )

    private fun UserProfile.toDto(): ProfileDto = ProfileDto(
        id = id,
        fullName = fullName,
        city = city,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        culturalHeritages = culturalHeritages.map { it.apiValue },
        dietaryPattern = dietaryPattern.apiValue,
        metabolicFlags = metabolicFlags.map { it.apiValue },
        ramadanMode = ramadanMode,
        wakeTime = wakeTime,
        sleepTime = sleepTime,
        chronotype = chronotype.apiValue,
    )
}
