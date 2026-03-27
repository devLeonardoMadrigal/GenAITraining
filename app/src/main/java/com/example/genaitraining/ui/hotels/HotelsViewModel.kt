package com.example.genaitraining.ui.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.model.HotelStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetHotelsUseCase
import com.example.genaitraining.domain.usecase.SetHotelStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotelsViewModel @Inject constructor(
    private val getHotelsUseCase: GetHotelsUseCase,
    private val setHotelStatusUseCase: SetHotelStatusUseCase,
    private val repository: SnowtoothRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HotelsState())
    val state = _state.asStateFlow()

    private val _effect = Channel<HotelsEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(HotelsIntent.LoadHotels)
        observeHotelStatusChanges()
    }

    fun handleIntent(intent: HotelsIntent) {
        when (intent) {
            is HotelsIntent.LoadHotels -> loadHotels()
            is HotelsIntent.UpdateHotelStatus -> updateHotelStatus(intent.id, intent.status)
        }
    }

    private fun loadHotels() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getHotelsUseCase()
                .onSuccess { hotels ->
                    _state.update { it.copy(hotels = hotels, isLoading = false, error = null) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message) }
                    _effect.send(HotelsEffect.ShowError(error.message ?: "Unknown error"))
                }
        }
    }

    private fun updateHotelStatus(id: String, status: HotelStatus) {
        viewModelScope.launch {
            setHotelStatusUseCase(id, status)
                .onSuccess { updatedHotel ->
                    updateLocalHotel(updatedHotel.id, updatedHotel.status)
                }
                .onFailure { error ->
                    _effect.send(HotelsEffect.ShowError(error.message ?: "Failed to update status"))
                }
        }
    }

    private fun observeHotelStatusChanges() {
        viewModelScope.launch {
            repository.observeHotelStatus().collect { updatedHotel ->
                updateLocalHotel(updatedHotel.id, updatedHotel.status)
            }
        }
    }

    private fun updateLocalHotel(id: String, status: HotelStatus) {
        _state.update { currentState ->
            val updatedList = currentState.hotels.map {
                if (it.id == id) it.copy(status = status) else it
            }
            currentState.copy(hotels = updatedList)
        }
    }
}
