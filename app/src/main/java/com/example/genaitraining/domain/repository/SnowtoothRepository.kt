package com.example.genaitraining.domain.repository

import com.example.genaitraining.domain.model.*
import kotlinx.coroutines.flow.Flow

interface SnowtoothRepository {
    suspend fun getLifts(): List<Lift>
    suspend fun getTrails(): List<Trail>
    suspend fun getHotels(): List<Hotel>
    suspend fun setLiftStatus(id: String, status: LiftStatus): Lift
    suspend fun setTrailStatus(id: String, status: TrailStatus): Trail
    suspend fun setHotelStatus(id: String, status: HotelStatus): Hotel
    fun observeLiftStatus(): Flow<Lift>
    fun observeTrailStatus(): Flow<Trail>
    fun observeHotelStatus(): Flow<Hotel>
}
