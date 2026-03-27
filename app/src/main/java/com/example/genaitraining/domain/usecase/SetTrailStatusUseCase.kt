package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import javax.inject.Inject

class SetTrailStatusUseCase @Inject constructor(
    private val repository: SnowtoothRepository
) {
    suspend operator fun invoke(id: String, status: TrailStatus): Result<Trail> = runCatching {
        repository.setTrailStatus(id, status)
    }
}
