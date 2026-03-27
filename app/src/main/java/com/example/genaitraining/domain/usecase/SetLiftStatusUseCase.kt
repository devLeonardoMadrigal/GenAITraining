package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import javax.inject.Inject

class SetLiftStatusUseCase @Inject constructor(
    private val repository: SnowtoothRepository
) {
    suspend operator fun invoke(id: String, status: LiftStatus): Result<Lift> = runCatching {
        repository.setLiftStatus(id, status)
    }
}
