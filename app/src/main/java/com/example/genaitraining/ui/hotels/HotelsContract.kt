package com.example.genaitraining.ui.hotels

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.model.HotelStatus

sealed interface HotelsIntent {
    data object LoadHotels : HotelsIntent
    data class UpdateHotelStatus(val id: String, val status: HotelStatus) : HotelsIntent
}

data class HotelsState(
    val hotels: List<Hotel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface HotelsEffect {
    data class ShowError(val message: String) : HotelsEffect
}
