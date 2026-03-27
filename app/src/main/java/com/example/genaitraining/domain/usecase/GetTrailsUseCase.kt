package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.repository.SnowtoothRepository
import javax.inject.Inject

class GetTrailsUseCase @Inject constructor(
    private val repository: SnowtoothRepository
) {
    suspend operator fun invoke(): Result<List<Trail>> = runCatching {
        repository.getTrails()
    }
}
