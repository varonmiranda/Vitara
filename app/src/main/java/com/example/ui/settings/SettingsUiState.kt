package com.example.ui.settings

import com.example.domain.model.CitySearchResult
import com.example.domain.model.ProfileDraft
import com.example.domain.model.SettingsFocusField
import com.example.domain.usecase.ProfileValidationErrors

sealed class ProbeStatus {
    data object Idle : ProbeStatus()
    data object Checking : ProbeStatus()
    data class Ok(val message: String) : ProbeStatus()
    data class Error(val message: String) : ProbeStatus()
}

data class SettingsUiState(
    val draft: ProfileDraft = ProfileDraft(),
    val errors: ProfileValidationErrors = ProfileValidationErrors(),
    val cityQuery: String = "",
    val cityResults: List<CitySearchResult> = emptyList(),
    val isSearchingCities: Boolean = false,
    val isLocating: Boolean = false,
    val isSavingProfile: Boolean = false,
    val darkMode: Boolean = false,
    val hasSupabaseUrl: Boolean = false,
    val hasSupabaseAnonKey: Boolean = false,
    val probeStatus: ProbeStatus = ProbeStatus.Idle,
    val focusField: SettingsFocusField = SettingsFocusField.GENERAL,
    val feedbackMessage: String? = null,
    val signedOut: Boolean = false,
    val cachedPlansCount: Int = 0,
)
