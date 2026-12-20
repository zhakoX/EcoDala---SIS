package com.ecodala.feature.submit.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.SubmissionRepository
import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubmitWasteUiState(
    val wasteType: WasteType = WasteType.Plastic,
    val quantity: Int = 5,
    val unit: String = "kg",
    val comment: String = "",
    val rewardPoints: Int = EcoRatingCalculator.pointsForWaste(WasteType.Plastic, 5.0, "kg"),
    val photoPath: String? = null,
    val isSubmitting: Boolean = false,
    val submitFailed: Boolean = false,
    val submitted: Boolean = false
)

class SubmitWasteViewModel(
    private val repository: SubmissionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SubmitWasteUiState())
    val uiState: StateFlow<SubmitWasteUiState> = _uiState.asStateFlow()
    private var preferredUnit = "kg"
    private var unitOverridden = false

    fun dirty(state: SubmitWasteUiState) =
        state.quantity != 5 || state.wasteType != WasteType.Plastic || state.comment.isNotEmpty() ||
            state.photoPath != null || state.unit != preferredUnit

    fun resetDraft() {
        unitOverridden = false
        _uiState.value = SubmitWasteUiState()
        updateUnit(preferredUnit)
    }

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                preferredUnit = settings.preferredUnit
                if (!unitOverridden) updateUnit(preferredUnit)
            }
        }
    }

    fun confirmPhoto(path: String, category: WasteType) {
        _uiState.update {
            it.copy(
                photoPath = path,
                wasteType = category,
                rewardPoints = calculateRewardPoints(category, it.quantity, it.unit)
            )
        }
    }

    fun onWasteTypeChange(value: WasteType) {
        _uiState.update {
            it.copy(
                wasteType = value,
                rewardPoints = calculateRewardPoints(value, it.quantity, it.unit)
            )
        }
    }

    fun onUnitChange(value: String) {
        unitOverridden = true
        updateUnit(value)
    }

    private fun updateUnit(value: String) {
        _uiState.update {
            it.copy(
                unit = value,
                rewardPoints = calculateRewardPoints(it.wasteType, it.quantity, value)
            )
        }
    }

    fun onCommentChange(value: String) {
        _uiState.update { it.copy(comment = value.take(1000)) }
    }

    fun increaseQuantity() {
        _uiState.update {
            val quantity = (it.quantity + 1).coerceAtMost(100000)
            it.copy(
                quantity = quantity,
                rewardPoints = calculateRewardPoints(it.wasteType, quantity, it.unit)
            )
        }
    }

    fun decreaseQuantity() {
        _uiState.update {
            val quantity = (it.quantity - 1).coerceAtLeast(1)
            it.copy(
                quantity = quantity,
                rewardPoints = calculateRewardPoints(it.wasteType, quantity, it.unit)
            )
        }
    }

    fun submitWaste() {
        val state = _uiState.value
        if (state.isSubmitting || state.submitted) return
        _uiState.update { it.copy(isSubmitting = true, submitFailed = false) }
        viewModelScope.launch {
            try {
                repository.add(state.wasteType, state.quantity, state.unit, state.comment.trim())
                _uiState.update { it.copy(submitted = true) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update { it.copy(isSubmitting = false, submitFailed = true) }
            }
        }
    }

    fun removePhoto() {
        _uiState.update { it.copy(photoPath = null) }
    }

    private fun calculateRewardPoints(type: WasteType, quantity: Int, unit: String): Int {
        return EcoRatingCalculator.pointsForWaste(type, quantity.toDouble(), unit)
    }

}
