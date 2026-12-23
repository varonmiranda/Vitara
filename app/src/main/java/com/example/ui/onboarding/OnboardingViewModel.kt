package com.example.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import com.example.domain.repository.VitaraRepository
import com.example.domain.usecase.ProfileValidationErrors
import com.example.domain.usecase.ValidateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class OnboardingStep(val title: String, val subtitle: String) {
    NAME("What should we call you?", "Saved to your profile for personal coaching context."),
    LOCATION("Where are you based?", "Used for local weather swaps and your IANA timezone."),
    FOOD_TRADITIONS("Food traditions you cook / eat", "Choose 1 to 4 traditions to shape meal suggestions."),
    DIETARY_PATTERN("Dietary pattern", "Select the option that best matches how you eat."),
    SLEEP_CHRONOTYPE("Wake, sleep & chronotype", "Times use your local 24-hour clock (awake window 10–20h)."),
    METABOLIC("Optional metabolic context", "Optional context, not a diagnosis. You can skip this step."),
    RAMADAN("Ramadan fasting", "Toggle on only if you want Suhoor and Iftar scheduling."),
}

data class OnboardingUiState(
    val stepIndex: Int = 0,
    val draft: ProfileDraft = ProfileDraft(),
    val errors: ProfileValidationErrors = ProfileValidationErrors(),
    val cityQuery: String = "",
    val cityResults: List<CitySearchResult> = emptyList(),
    val isSearchingCities: Boolean = false,
    val isLocating: Boolean = false,
    val isSaving: Boolean = false,
    val submitError: String? = null,
    val completed: Boolean = false,
) {
    val currentStep: OnboardingStep get() = OnboardingStep.entries[stepIndex]
    val isFirstStep: Boolean get() = stepIndex == 0
    val isLastStep: Boolean get() = stepIndex == OnboardingStep.entries.lastIndex
}

class OnboardingViewModel(
    private val repository: VitaraRepository,
    private val locationHelper: DeviceLocationHelper,
    private val validateProfile: ValidateProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update {
        it.copy(draft = it.draft.copy(fullName = value), errors = it.errors.copy(fullName = null))
    }

    fun onCityQueryChange(value: String) = _uiState.update { it.copy(cityQuery = value) }

    fun onSearchCities() {
        val query = _uiState.value.cityQuery.trim()
        if (query.length < 2) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingCities = true, submitError = null) }
            when (val res = repository.searchCities(query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSearchingCities = false, cityResults = res.data)
                }
                is ApiResult.Offline -> _uiState.update {
                    it.copy(isSearchingCities = false, submitError = res.message)
                }
                is ApiResult.NetworkFailure -> _uiState.update {
                    it.copy(isSearchingCities = false, submitError = res.message)
                }
                is ApiResult.ServerError -> _uiState.update {
                    it.copy(isSearchingCities = false, submitError = res.message)
                }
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
            submitError = null,
        )
    }

    fun onUseDeviceLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true, submitError = null) }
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
        val current = state.draft.culturalHeritages.toMutableList()
        if (current.contains(heritage)) current.remove(heritage) else if (current.size < 4) current.add(heritage)
        state.copy(draft = state.draft.copy(culturalHeritages = current), errors = state.errors.copy(culturalHeritages = null))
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
        val current = state.draft.metabolicFlags.toMutableList()
        if (current.contains(flag)) current.remove(flag) else current.add(flag)
        state.copy(draft = state.draft.copy(metabolicFlags = current))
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

    fun onBack() {
        _uiState.update {
            if (it.stepIndex > 0) it.copy(stepIndex = it.stepIndex - 1, submitError = null) else it
        }
    }

    fun onNextOrFinish() {
        val state = _uiState.value
        val fullErrors = validateProfile(state.draft)
        val stepValid = when (state.currentStep) {
            OnboardingStep.NAME -> fullErrors.fullName == null
            OnboardingStep.LOCATION -> fullErrors.location == null
            OnboardingStep.FOOD_TRADITIONS -> fullErrors.culturalHeritages == null
            OnboardingStep.DIETARY_PATTERN -> fullErrors.dietaryPattern == null
            OnboardingStep.SLEEP_CHRONOTYPE -> fullErrors.sleepWake == null && fullErrors.chronotype == null
            OnboardingStep.METABOLIC -> true
            OnboardingStep.RAMADAN -> fullErrors.ramadan == null
        }
        if (!stepValid) {
            _uiState.update { it.copy(errors = fullErrors) }
            return
        }
        if (!state.isLastStep) {
            _uiState.update { it.copy(stepIndex = it.stepIndex + 1, submitError = null) }
            return
        }
        submitOnboarding()
    }

    private fun submitOnboarding() {
        val state = _uiState.value
        if (state.isSaving) return
        val errors = validateProfile(state.draft)
        if (!errors.isValid) {
            _uiState.update { it.copy(errors = errors, submitError = "Check highlighted fields before saving.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, submitError = null) }
            val session = repository.session.first()
            if (session == null) {
                _uiState.update { it.copy(isSaving = false, submitError = "Session missing. Please sign in again.") }
                return@launch
            }
            val profile = state.draft.toUserProfile(session.userId)
            when (val saveRes = repository.upsertProfile(profile, state.draft.ramadanSettings)) {
                is ApiResult.Success -> {
                    when (val planRes = repository.generateDailyPlan(ramadanSettings = state.draft.ramadanSettings)) {
                        is ApiResult.Success,
                        is ApiResult.Offline -> _uiState.update { it.copy(isSaving = false, completed = true) }
                        is ApiResult.ValidationError -> _uiState.update {
                            it.copy(isSaving = false, submitError = planRes.message)
                        }
                        is ApiResult.Unauthorized -> _uiState.update {
                            it.copy(isSaving = false, submitError = planRes.message)
                        }
                        is ApiResult.ServerError -> _uiState.update {
                            it.copy(isSaving = false, completed = true, submitError = planRes.message)
                        }
                        is ApiResult.NetworkFailure -> _uiState.update {
                            it.copy(isSaving = false, completed = true)
                        }
                        is ApiResult.NotConfigured -> _uiState.update {
                            it.copy(isSaving = false, submitError = planRes.message)
                        }
                    }
                }
                is ApiResult.ValidationError -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
                is ApiResult.ServerError -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
                is ApiResult.NetworkFailure -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
                is ApiResult.Offline -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
                is ApiResult.Unauthorized -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
                is ApiResult.NotConfigured -> _uiState.update { it.copy(isSaving = false, submitError = saveRes.message) }
            }
        }
    }

    class Factory(
        private val repository: VitaraRepository,
        private val locationHelper: DeviceLocationHelper,
        private val validateProfile: ValidateProfileUseCase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(repository, locationHelper, validateProfile) as T
        }
    }
}
