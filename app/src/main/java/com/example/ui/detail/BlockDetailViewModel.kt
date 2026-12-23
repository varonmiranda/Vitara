package com.example.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.CulturalFoodItem
import com.example.domain.model.ScheduleBlock
import com.example.domain.model.WorkoutCatalogItem
import com.example.domain.repository.VitaraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BlockDetailUiState(
    val isLoading: Boolean = true,
    val planDate: String = "",
    val isIndoorOverride: Boolean = false,
    val block: ScheduleBlock? = null,
    val workoutCatalog: WorkoutCatalogItem? = null,
    val foodCatalog: CulturalFoodItem? = null,
)

class BlockDetailViewModel(
    private val planId: String,
    private val blockId: String,
    private val repository: VitaraRepository,
) : ViewModel() {

    private val workoutCatalog = MutableStateFlow<WorkoutCatalogItem?>(null)
    private val foodCatalog = MutableStateFlow<CulturalFoodItem?>(null)
    private var loadedWorkoutId: String? = null
    private var loadedFoodId: String? = null

    val uiState: StateFlow<BlockDetailUiState> = combine(
        repository.observePlanById(planId),
        workoutCatalog,
        foodCatalog,
    ) { plan, workout, food ->
        val block = plan?.blocks?.firstOrNull { it.id == blockId }
        val wId = block?.workout?.id
        if (!wId.isNullOrBlank() && wId != loadedWorkoutId) {
            loadedWorkoutId = wId
            viewModelScope.launch { workoutCatalog.value = repository.lookupWorkout(wId) }
        }
        val fId = block?.foodSlot
        if (!fId.isNullOrBlank() && fId != loadedFoodId) {
            loadedFoodId = fId
            viewModelScope.launch { foodCatalog.value = repository.lookupCulturalFood(fId) }
        }
        BlockDetailUiState(
            isLoading = false,
            planDate = plan?.planDate.orEmpty(),
            isIndoorOverride = plan?.isIndoorOverride ?: false,
            block = block,
            workoutCatalog = workout,
            foodCatalog = food,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BlockDetailUiState(),
    )

    class Factory(
        private val planId: String,
        private val blockId: String,
        private val repository: VitaraRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BlockDetailViewModel(planId, blockId, repository) as T
    }
}
