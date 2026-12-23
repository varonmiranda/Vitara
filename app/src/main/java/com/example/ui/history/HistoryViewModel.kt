package com.example.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.network.ApiResult
import com.example.domain.model.DailyPlan
import com.example.domain.repository.VitaraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val plans: List<DailyPlan> = emptyList(),
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true,
    val errorMessage: String? = null,
    val needsSignIn: Boolean = false,
)

class HistoryViewModel(
    private val repository: VitaraRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val needsSignIn = MutableStateFlow(false)

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.cachedPlans,
        repository.isOnline,
        isRefreshing,
        errorMessage,
        needsSignIn,
    ) { plans, online, refreshing, err, signIn ->
        HistoryUiState(
            plans = plans,
            isRefreshing = refreshing,
            isOnline = online,
            errorMessage = err,
            needsSignIn = signIn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState(),
    )

    init {
        refresh()
    }

    fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            errorMessage.value = null
            when (val res = repository.fetchPlanHistory()) {
                is ApiResult.Success -> Unit
                is ApiResult.Unauthorized -> needsSignIn.value = true
                is ApiResult.Offline -> errorMessage.value = res.message
                is ApiResult.ServerError -> errorMessage.value = res.message
                is ApiResult.NetworkFailure -> errorMessage.value = res.message
                is ApiResult.ValidationError -> errorMessage.value = res.message
                is ApiResult.NotConfigured -> errorMessage.value = res.message
            }
            isRefreshing.value = false
        }
    }

    class Factory(private val repository: VitaraRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryViewModel(repository) as T
    }
}
