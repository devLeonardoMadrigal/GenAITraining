package com.example.genaitraining.ui.lifts

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus

sealed interface LiftsIntent {
    data object LoadLifts : LiftsIntent
    data class RefreshLiftStatus(val id: String, val status: LiftStatus) : LiftsIntent
}

data class LiftsState(
    val lifts: List<Lift> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface LiftsEffect {
    data class ShowError(val message: String) : LiftsEffect
}
