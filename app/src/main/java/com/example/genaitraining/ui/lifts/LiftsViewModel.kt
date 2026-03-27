package com.example.genaitraining.ui.lifts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetLiftsUseCase
import com.example.genaitraining.domain.usecase.SetLiftStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiftsViewModel @Inject constructor(
    private val getLiftsUseCase: GetLiftsUseCase,
    private val setLiftStatusUseCase: SetLiftStatusUseCase,
    private val repository: SnowtoothRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LiftsState())
    val state = _state.asStateFlow()

    private val _effect = Channel<LiftsEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(LiftsIntent.LoadLifts)
        observeLiftStatusChanges()
    }

    fun handleIntent(intent: LiftsIntent) {
        when (intent) {
            is LiftsIntent.LoadLifts -> loadLifts()
            is LiftsIntent.RefreshLiftStatus -> updateLiftStatus(intent.id, intent.status)
        }
    }

    private fun loadLifts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getLiftsUseCase()
                .onSuccess { lifts ->
                    _state.update { it.copy(lifts = lifts, isLoading = false, error = null) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message) }
                    _effect.send(LiftsEffect.ShowError(error.message ?: "Unknown error"))
                }
        }
    }

    private fun updateLiftStatus(id: String, status: LiftStatus) {
        viewModelScope.launch {
            setLiftStatusUseCase(id, status)
                .onSuccess { updatedLift ->
                    updateLocalLift(updatedLift.id, updatedLift.status)
                }
                .onFailure { error ->
                    _effect.send(LiftsEffect.ShowError(error.message ?: "Failed to update status"))
                }
        }
    }

    private fun observeLiftStatusChanges() {
        viewModelScope.launch {
            repository.observeLiftStatus().collect { updatedLift ->
                updateLocalLift(updatedLift.id, updatedLift.status)
            }
        }
    }

    private fun updateLocalLift(id: String, status: LiftStatus) {
        _state.update { currentState ->
            val updatedList = currentState.lifts.map {
                if (it.id == id) it.copy(status = status) else it
            }
            currentState.copy(lifts = updatedList)
        }
    }
}
