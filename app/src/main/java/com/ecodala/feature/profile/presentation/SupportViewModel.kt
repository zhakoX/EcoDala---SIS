package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SupportUiState(
    val message: String = "",
    val selectedTopic: String = "Recycling point issue",
    val topics: List<String> = listOf(
        "Recycling point issue",
        "Waste submission",
        "Eco points",
        "Account and profile",
        "AI scanner"
    ),
    val faqs: List<SupportFaq> = listOf(
        SupportFaq("How are EcoPoints counted?", "Points are added after a confirmed waste submission or completed challenge."),
        SupportFaq("Can I suggest a new recycling point?", "Share the address and accepted materials with your chosen recipient using the share button."),
        SupportFaq("Which cities are supported?", "Coverage depends on available local data. Check the area you are interested in.")
    )
)

data class SupportFaq(
    val question: String,
    val answer: String
)

class SupportViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SupportUiState())
    val uiState: StateFlow<SupportUiState> = _uiState.asStateFlow()

    fun selectTopic(topic: String) {
        _uiState.update { it.copy(selectedTopic = topic) }
    }

    fun updateMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }

}
