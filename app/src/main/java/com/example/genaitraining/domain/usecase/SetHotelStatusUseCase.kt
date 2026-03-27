package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.model.HotelStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import javax.inject.Inject

class SetHotelStatusUseCase @Inject constructor(
    private val repository: SnowtoothRepository
) {
    suspend operator fun invoke(id: String, status: HotelStatus): Result<Hotel> = runCatching {
        repository.setHotelStatus(id, status)
    }
}
