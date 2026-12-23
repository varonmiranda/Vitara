package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AuthSession
import com.example.domain.model.RamadanCalculationMethod
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.RamadanSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vitaraDataStore: DataStore<Preferences> by preferencesDataStore(name = "vitara_prefs")

class PreferencesStore(
    private val context: Context,
) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    // Supabase Auth session keys
    private val accessTokenKey = stringPreferencesKey("auth_access_token")
    private val refreshTokenKey = stringPreferencesKey("auth_refresh_token")
    private val userIdKey = stringPreferencesKey("auth_user_id")
    private val userEmailKey = stringPreferencesKey("auth_user_email")
    private val expiresAtKey = longPreferencesKey("auth_expires_at")

    // Explicit Ramadan user choice (never picked silently)
    private val ramadanInputModeKey = stringPreferencesKey("ramadan_input_mode")
    private val ramadanMethodKey = stringPreferencesKey("ramadan_method")
    private val ramadanFajrKey = stringPreferencesKey("ramadan_fajr_at")
    private val ramadanIftarKey = stringPreferencesKey("ramadan_iftar_at")
    private val ramadanNextFajrKey = stringPreferencesKey("ramadan_next_fajr_at")

    val darkThemeEnabled: Flow<Boolean> = context.vitaraDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: false
    }

    val session: Flow<AuthSession?> = context.vitaraDataStore.data.map { prefs ->
        val access = prefs[accessTokenKey].orEmpty()
        val refresh = prefs[refreshTokenKey].orEmpty()
        val uid = prefs[userIdKey].orEmpty()
        if (access.isBlank() || uid.isBlank()) {
            null
        } else {
            AuthSession(
                accessToken = access,
                refreshToken = refresh,
                userId = uid,
                email = prefs[userEmailKey].orEmpty(),
                expiresAtEpochSec = prefs[expiresAtKey] ?: 0L,
            )
        }
    }

    val ramadanSettings: Flow<RamadanSettings> = context.vitaraDataStore.data.map { prefs ->
        val mode = prefs[ramadanInputModeKey]?.let { raw ->
            RamadanInputMode.entries.firstOrNull { it.name == raw }
        } ?: RamadanInputMode.METHOD
        RamadanSettings(
            inputMode = mode,
            calculationMethod = RamadanCalculationMethod.fromApi(prefs[ramadanMethodKey]),
            fajrAtIso = prefs[ramadanFajrKey].orEmpty(),
            iftarAtIso = prefs[ramadanIftarKey].orEmpty(),
            nextFajrAtIso = prefs[ramadanNextFajrKey].orEmpty(),
        )
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.vitaraDataStore.edit { prefs -> prefs[darkThemeKey] = enabled }
    }

    suspend fun saveSession(session: AuthSession) {
        context.vitaraDataStore.edit { prefs ->
            prefs[accessTokenKey] = session.accessToken
            prefs[refreshTokenKey] = session.refreshToken
            prefs[userIdKey] = session.userId
            prefs[userEmailKey] = session.email
            prefs[expiresAtKey] = session.expiresAtEpochSec
        }
    }

    suspend fun clearSession() {
        context.vitaraDataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(refreshTokenKey)
            prefs.remove(userIdKey)
            prefs.remove(userEmailKey)
            prefs.remove(expiresAtKey)
        }
    }

    suspend fun saveRamadanSettings(settings: RamadanSettings) {
        context.vitaraDataStore.edit { prefs ->
            prefs[ramadanInputModeKey] = settings.inputMode.name
            if (settings.calculationMethod != null) {
                prefs[ramadanMethodKey] = settings.calculationMethod.apiValue
            } else {
                prefs.remove(ramadanMethodKey)
            }
            prefs[ramadanFajrKey] = settings.fajrAtIso
            prefs[ramadanIftarKey] = settings.iftarAtIso
            prefs[ramadanNextFajrKey] = settings.nextFajrAtIso
        }
    }
}
