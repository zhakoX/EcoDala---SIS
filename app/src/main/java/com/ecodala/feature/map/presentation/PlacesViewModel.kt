package com.ecodala.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.data.remote.PlaceDto
import com.ecodala.core.data.repository.PlacesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class PlacesState(
    val topic: String = "recycling",
    val page: Int = 0,
    val items: List<PlaceDto> = emptyList(),
    val busy: Boolean = false,
    val more: Boolean = true,
    val error: Int? = null
)

class PlacesViewModel(private val repository: PlacesRepository) : ViewModel() {
    private val state = MutableStateFlow(PlacesState())
    val ui = state.asStateFlow()
    private var job: Job? = null

    fun reset(topic: String = "recycling") {
        job?.cancel()
        state.value = PlacesState(topic)
    }

    fun next() {
        val old = state.value
        if (old.busy || !old.more) return
        state.value = old.copy(busy = true, error = null)
        job = viewModelScope.launch {
            try {
                val result = repository.search(old.topic, old.page + 1)
                state.value = old.copy(
                    page = old.page + 1,
                    items = (old.items + result.items).distinctBy { it.id },
                    more = result.more,
                    error = if (result.unmatched) 424 else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.value = old.copy(error = (e as? HttpException)?.code() ?: 0)
            }
        }
    }
}
