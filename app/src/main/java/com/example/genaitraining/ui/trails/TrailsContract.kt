package com.example.genaitraining.ui.trails

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus

sealed interface TrailsIntent {
    data object LoadTrails : TrailsIntent
    data class UpdateTrailStatus(val id: String, val status: TrailStatus) : TrailsIntent
}

data class TrailsState(
    val trails: List<Trail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface TrailsEffect {
    data class ShowError(val message: String) : TrailsEffect
}
