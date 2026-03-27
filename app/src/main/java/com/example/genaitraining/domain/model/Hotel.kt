package com.example.genaitraining.domain.model

data class Hotel(
    val id: String,
    val name: String,
    val status: HotelStatus
)

enum class HotelStatus {
    OPEN, CLOSED
}
