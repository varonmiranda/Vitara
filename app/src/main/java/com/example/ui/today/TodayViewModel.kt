package com.example.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.network.ApiResult
import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.DailyPlan
import com.example.domain.model.SettingsFocusField
import com.example.domain.repository.VitaraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

sealed class TodayErrorState {
    data class Validation(
        val code: String,
        val message: String,
        val focusField: SettingsFocusField,
    ) : TodayErrorState()

    data class Server(val message: String) : TodayErrorState()
}

data class TodayUiState(
    val selectedDayOffset: Int = 0,
    val planDate: String = "",
    val timezoneLabel: String = "",
    val plan: DailyPlan? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true,
    val isShowingOfflineCache: Boolean = false,
    val errorState: TodayErrorState? = null,
    val needsSignIn: Boolean = false,
)

class TodayViewModel(
    private val repository: VitaraRepository,
) : ViewModel() {

    private val dayOffset = MutableStateFlow(0)
    private val isRefreshing = MutableStateFlow(false)
    private val isLoading = MutableStateFlow(false)
    private val errorState = MutableStateFlow<TodayErrorState?>(null)
    private val needsSignIn = MutableStateFlow(false)
    private val showingOfflineCache = MutableStateFlow(false)

    private data class Flags(
        val offset: Int,
        val refreshing: Boolean,
        val loading: Boolean,
        val error: TodayErrorState?,
        val signIn: Boolean,
        val offlineCache: Boolean,
    )

    private val flagsFlow = combine(
        dayOffset,
        isRefreshing,
        isLoading,
        errorState,
        combine(needsSignIn, showingOfflineCache) { a, b -> a to b },
    ) { offset, refreshing, loading, err, (signIn, offlineCache) ->
        Flags(offset, refreshing, loading, err, signIn, offlineCache)
    }

    val uiState: StateFlow<TodayUiState> = combine(
        repository.cachedProfile,
        repository.cachedPlans,
        repository.isOnline,
        flagsFlow,
    ) { profile, plans, online, flags ->
        val tz = profile?.timezone?.takeIf { it.isNotBlank() } ?: TimeZone.getDefault().id
        val targetDate = ScheduleTimeUtils.dateInTimezone(tz, flags.offset)
        val matchedPlan = plans.firstOrNull { it.planDate == targetDate }
            ?: if (flags.offset == 0) plans.firstOrNull() else null

        TodayUiState(
            selectedDayOffset = flags.offset,
            planDate = targetDate,
            timezoneLabel = tz,
            plan = matchedPlan,
            isLoading = flags.loading && matchedPlan == null,
            isRefreshing = flags.refreshing,
            isOnline = online,
            isShowingOfflineCache = (!online || flags.offlineCache) && matchedPlan != null,
            errorState = flags.error,
            needsSignIn = flags.signIn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(),
    )

    fun onSelectDay(offset: Int) {
        dayOffset.value = offset.coerceIn(0, 1)
        errorState.value = null
    }

    fun onRefreshOrGenerate(isPullRefresh: Boolean = false) {
        if (isRefreshing.value || isLoading.value) return
        val current = uiState.value
        val requestDate = if (current.selectedDayOffset == 1) current.planDate else null
        viewModelScope.launch {
            if (isPullRefresh) isRefreshing.value = true else isLoading.value = true
            errorState.value = null
            showingOfflineCache.value = false

            when (val res = repository.generateDailyPlan(planDate = requestDate)) {
                is ApiResult.Success -> {
                    showingOfflineCache.value = false
                }
                is ApiResult.Offline -> {
                    showingOfflineCache.value = true
                    if (uiState.value.plan == null) {
                        errorState.value = TodayErrorState.Server(res.message)
                    }
                }
                is ApiResult.Unauthorized -> {
                    needsSignIn.value = true
                }
                is ApiResult.ValidationError -> {
                    errorState.value = TodayErrorState.Validation(
                        code = res.code,
                        message = res.message,
                        focusField = res.focusField,
                    )
                }
                is ApiResult.ServerError -> {
                    errorState.value = TodayErrorState.Server(res.message)
                }
                is ApiResult.NetworkFailure -> {
                    showingOfflineCache.value = true
                    errorState.value = TodayErrorState.Server(res.message)
                }
                is ApiResult.NotConfigured -> {
                    errorState.value = TodayErrorState.Server(res.message)
                }
            }

            isRefreshing.value = false
            isLoading.value = false
        }
    }

    class Factory(private val repository: VitaraRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TodayViewModel(repository) as T
    }
}
