package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.repository.SnowtoothRepository
import javax.inject.Inject

class GetHotelsUseCase @Inject constructor(
    private val repository: SnowtoothRepository
) {
    suspend operator fun invoke(): Result<List<Hotel>> = runCatching {
        repository.getHotels()
    }
}
