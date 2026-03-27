package com.example.genaitraining.ui.trails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetTrailsUseCase
import com.example.genaitraining.domain.usecase.SetTrailStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrailsViewModel @Inject constructor(
    private val getTrailsUseCase: GetTrailsUseCase,
    private val setTrailStatusUseCase: SetTrailStatusUseCase,
    private val repository: SnowtoothRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TrailsState())
    val state = _state.asStateFlow()

    private val _effect = Channel<TrailsEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(TrailsIntent.LoadTrails)
        observeTrailStatusChanges()
    }

    fun handleIntent(intent: TrailsIntent) {
        when (intent) {
            is TrailsIntent.LoadTrails -> loadTrails()
            is TrailsIntent.UpdateTrailStatus -> updateTrailStatus(intent.id, intent.status)
        }
    }

    private fun loadTrails() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getTrailsUseCase()
                .onSuccess { trails ->
                    _state.update { it.copy(trails = trails, isLoading = false, error = null) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message) }
                    _effect.send(TrailsEffect.ShowError(error.message ?: "Unknown error"))
                }
        }
    }

    private fun updateTrailStatus(id: String, status: TrailStatus) {
        viewModelScope.launch {
            setTrailStatusUseCase(id, status)
                .onSuccess { updatedTrail ->
                    updateLocalTrail(updatedTrail.id, updatedTrail.status)
                }
                .onFailure { error ->
                    _effect.send(TrailsEffect.ShowError(error.message ?: "Failed to update status"))
                }
        }
    }

    private fun observeTrailStatusChanges() {
        viewModelScope.launch {
            repository.observeTrailStatus().collect { updatedTrail ->
                updateLocalTrail(updatedTrail.id, updatedTrail.status)
            }
        }
    }

    private fun updateLocalTrail(id: String, status: TrailStatus) {
        _state.update { currentState ->
            val updatedList = currentState.trails.map {
                if (it.id == id) it.copy(status = status) else it
            }
            currentState.copy(trails = updatedList)
        }
    }
}
