package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.config.AppConfig
import com.example.core.location.DeviceLocationHelper
import com.example.core.network.ApiResult
import com.example.domain.model.Chronotype
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DietaryPattern
import com.example.domain.model.MetabolicFlag
import com.example.domain.model.ProfileDraft
import com.example.domain.model.RamadanCalculationMethod
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.SettingsFocusField
import com.example.domain.repository.VitaraRepository
import com.example.domain.usecase.ValidateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: VitaraRepository,
    private val appConfig: AppConfig,
    private val locationHelper: DeviceLocationHelper,
    private val validateProfile: ValidateProfileUseCase,
    initialFocusField: SettingsFocusField = SettingsFocusField.GENERAL,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            hasSupabaseUrl = appConfig.hasSupabaseUrl,
            hasSupabaseAnonKey = appConfig.hasAnonKey,
            focusField = initialFocusField,
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = repository.cachedProfile.first()
            val ramadan = repository.ramadanSettings.first()
            val draft = if (profile != null) {
                ProfileDraft.fromProfile(profile, ramadan)
            } else {
                ProfileDraft(ramadanSettings = ramadan)
            }
            _uiState.update { it.copy(draft = draft) }
        }
        viewModelScope.launch {
            repository.darkMode.collect { enabled ->
                _uiState.update { it.copy(darkMode = enabled) }
            }
        }
        viewModelScope.launch {
            repository.cachedPlans.collect { plans ->
                _uiState.update { it.copy(cachedPlansCount = plans.size) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update {
        it.copy(draft = it.draft.copy(fullName = value), errors = it.errors.copy(fullName = null))
    }

    fun onCityQueryChange(value: String) = _uiState.update { it.copy(cityQuery = value) }

    fun onSearchCities() {
        val query = _uiState.value.cityQuery.trim()
        if (query.length < 2) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingCities = true) }
            when (val res = repository.searchCities(query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isSearchingCities = false, cityResults = res.data) }
                is ApiResult.Offline -> _uiState.update { it.copy(isSearchingCities = false, feedbackMessage = res.message) }
                is ApiResult.NetworkFailure -> _uiState.update { it.copy(isSearchingCities = false, feedbackMessage = res.message) }
                is ApiResult.ServerError -> _uiState.update { it.copy(isSearchingCities = false, feedbackMessage = res.message) }
                else -> _uiState.update { it.copy(isSearchingCities = false) }
            }
        }
    }

    fun onSelectCity(city: CitySearchResult) = _uiState.update {
        it.copy(
            draft = it.draft.copy(
                city = city.displayLabel,
                latitude = city.latitude,
                longitude = city.longitude,
                timezone = city.timezone,
            ),
            cityResults = emptyList(),
            cityQuery = city.city,
            errors = it.errors.copy(location = null),
        )
    }

    fun onUseDeviceLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true) }
            locationHelper.getLastKnownCity()
                .onSuccess { loc ->
                    _uiState.update {
                        it.copy(
                            isLocating = false,
                            draft = it.draft.copy(
                                city = loc.city,
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                timezone = loc.timezone,
                            ),
                            errors = it.errors.copy(location = null),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLocating = false,
                            errors = it.errors.copy(location = err.message ?: "Location unavailable."),
                        )
                    }
                }
        }
    }

    fun onTimezoneChange(value: String) = _uiState.update {
        it.copy(draft = it.draft.copy(timezone = value), errors = it.errors.copy(location = null))
    }

    fun onToggleHeritage(heritage: CulturalHeritage) = _uiState.update { state ->
        val list = state.draft.culturalHeritages.toMutableList()
        if (list.contains(heritage)) list.remove(heritage) else if (list.size < 4) list.add(heritage)
        state.copy(draft = state.draft.copy(culturalHeritages = list), errors = state.errors.copy(culturalHeritages = null))
    }

    fun onSelectDiet(pattern: DietaryPattern) = _uiState.update {
        it.copy(draft = it.draft.copy(dietaryPattern = pattern), errors = it.errors.copy(dietaryPattern = null))
    }

    fun onWakeTimeChange(value: String) = _uiState.update {
        it.copy(draft = it.draft.copy(wakeTime = value), errors = it.errors.copy(sleepWake = null))
    }

    fun onSleepTimeChange(value: String) = _uiState.update {
        it.copy(draft = it.draft.copy(sleepTime = value), errors = it.errors.copy(sleepWake = null))
    }

    fun onSelectChronotype(chronotype: Chronotype) = _uiState.update {
        it.copy(draft = it.draft.copy(chronotype = chronotype), errors = it.errors.copy(chronotype = null))
    }

    fun onToggleMetabolicFlag(flag: MetabolicFlag) = _uiState.update { state ->
        val list = state.draft.metabolicFlags.toMutableList()
        if (list.contains(flag)) list.remove(flag) else list.add(flag)
        state.copy(draft = state.draft.copy(metabolicFlags = list))
    }

    fun onToggleRamadanMode(enabled: Boolean) = _uiState.update {
        it.copy(draft = it.draft.copy(ramadanMode = enabled), errors = it.errors.copy(ramadan = null))
    }

    fun onRamadanInputModeChange(mode: RamadanInputMode) = _uiState.update {
        it.copy(
            draft = it.draft.copy(ramadanSettings = it.draft.ramadanSettings.copy(inputMode = mode)),
            errors = it.errors.copy(ramadan = null),
        )
    }

    fun onSelectRamadanMethod(method: RamadanCalculationMethod) = _uiState.update {
        it.copy(
            draft = it.draft.copy(ramadanSettings = it.draft.ramadanSettings.copy(calculationMethod = method)),
            errors = it.errors.copy(ramadan = null),
        )
    }

    fun onFajrChange(value: String) = _uiState.update {
        it.copy(
            draft = it.draft.copy(ramadanSettings = it.draft.ramadanSettings.copy(fajrAtIso = value)),
            errors = it.errors.copy(ramadan = null),
        )
    }

    fun onIftarChange(value: String) = _uiState.update {
        it.copy(
            draft = it.draft.copy(ramadanSettings = it.draft.ramadanSettings.copy(iftarAtIso = value)),
            errors = it.errors.copy(ramadan = null),
        )
    }

    fun onNextFajrChange(value: String) = _uiState.update {
        it.copy(
            draft = it.draft.copy(ramadanSettings = it.draft.ramadanSettings.copy(nextFajrAtIso = value)),
            errors = it.errors.copy(ramadan = null),
        )
    }

    fun onSaveProfile() {
        val state = _uiState.value
        if (state.isSavingProfile) return
        val errors = validateProfile(state.draft)
        if (!errors.isValid) {
            _uiState.update { it.copy(errors = errors, feedbackMessage = "Please fix highlighted fields.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true) }
            val session = repository.session.first()
            if (session == null) {
                _uiState.update { it.copy(isSavingProfile = false, signedOut = true) }
                return@launch
            }
            when (val res = repository.upsertProfile(state.draft.toUserProfile(session.userId), state.draft.ramadanSettings)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSavingProfile = false, feedbackMessage = "Profile saved.")
                }
                is ApiResult.Unauthorized -> _uiState.update { it.copy(isSavingProfile = false, signedOut = true) }
                is ApiResult.ValidationError -> _uiState.update { it.copy(isSavingProfile = false, feedbackMessage = res.message) }
                is ApiResult.ServerError -> _uiState.update { it.copy(isSavingProfile = false, feedbackMessage = res.message) }
                is ApiResult.Offline -> _uiState.update { it.copy(isSavingProfile = false, feedbackMessage = res.message) }
                is ApiResult.NetworkFailure -> _uiState.update { it.copy(isSavingProfile = false, feedbackMessage = res.message) }
                is ApiResult.NotConfigured -> _uiState.update { it.copy(isSavingProfile = false, feedbackMessage = res.message) }
            }
        }
    }

    fun onToggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun onProbeBackend() {
        if (_uiState.value.probeStatus is ProbeStatus.Checking) return
        viewModelScope.launch {
            _uiState.update { it.copy(probeStatus = ProbeStatus.Checking) }
            when (val res = repository.probeEdgeFunction()) {
                is ApiResult.Success -> _uiState.update { it.copy(probeStatus = ProbeStatus.Ok(res.data)) }
                is ApiResult.Unauthorized -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
                is ApiResult.Offline -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
                is ApiResult.ServerError -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
                is ApiResult.ValidationError -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
                is ApiResult.NetworkFailure -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
                is ApiResult.NotConfigured -> _uiState.update { it.copy(probeStatus = ProbeStatus.Error(res.message)) }
            }
        }
    }

    fun onClearCache() {
        viewModelScope.launch {
            repository.clearLocalCache()
            _uiState.update { it.copy(feedbackMessage = "Local plan cache cleared.") }
        }
    }

    fun onSignOut() {
        viewModelScope.launch {
            repository.signOut()
            _uiState.update { it.copy(signedOut = true) }
        }
    }

    fun onFeedbackDismissed() = _uiState.update { it.copy(feedbackMessage = null) }

    class Factory(
        private val repository: VitaraRepository,
        private val appConfig: AppConfig,
        private val locationHelper: DeviceLocationHelper,
        private val validateProfile: ValidateProfileUseCase,
        private val initialFocusField: SettingsFocusField,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                repository = repository,
                appConfig = appConfig,
                locationHelper = locationHelper,
                validateProfile = validateProfile,
                initialFocusField = initialFocusField,
            ) as T
        }
    }
}
