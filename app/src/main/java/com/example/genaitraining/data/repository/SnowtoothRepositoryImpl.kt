package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloClient
import com.example.genaitraining.*
import com.example.genaitraining.data.mapper.toDomain
import com.example.genaitraining.data.mapper.toGraphQL
import com.example.genaitraining.domain.model.*
import com.example.genaitraining.domain.repository.SnowtoothRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import javax.inject.Inject

class SnowtoothRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
) : SnowtoothRepository {

    override suspend fun getLifts(): List<Lift> {
        return apolloClient.query(GetAllLiftsQuery())
            .execute()
            .data
            ?.allLifts
            ?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun getTrails(): List<Trail> {
        return apolloClient.query(GetAllTrailsQuery())
            .execute()
            .data
            ?.allTrails
            ?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun getHotels(): List<Hotel> {
        return apolloClient.query(GetAllHotelsQuery())
            .execute()
            .data
            ?.allHotels
            ?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun setLiftStatus(id: String, status: LiftStatus): Lift {
        val result = apolloClient.mutation(SetLiftStatusMutation(id, status.toGraphQL()))
            .execute()
            .data?.setLiftStatus ?: throw Exception("Failed to set lift status")
        
        return Lift(result.id, "", result.status?.toDomain() ?: LiftStatus.CLOSED, 0, false, 0)
    }

    override suspend fun setTrailStatus(id: String, status: TrailStatus): Trail {
        val result = apolloClient.mutation(SetTrailStatusMutation(id, status.toGraphQL()))
            .execute()
            .data?.setTrailStatus ?: throw Exception("Failed to set trail status")
            
        return Trail(result.id, "", result.status?.toDomain() ?: TrailStatus.CLOSED, "", false, false, false)
    }

    override suspend fun setHotelStatus(id: String, status: HotelStatus): Hotel {
        val result = apolloClient.mutation(SetHotelStatusMutation(id, status.toGraphQL()))
            .execute()
            .data?.setHotelStatus ?: throw Exception("Failed to set hotel status")
            
        return Hotel(result.id, "", result.status?.toDomain() ?: HotelStatus.CLOSED)
    }

    override fun observeLiftStatus(): Flow<Lift> {
        return apolloClient.subscription(OnLiftStatusChangeSubscription())
            .toFlow()
            .mapNotNull { it.data?.liftStatusChange?.toDomain() }
    }

    override fun observeTrailStatus(): Flow<Trail> {
        return apolloClient.subscription(OnTrailStatusChangeSubscription())
            .toFlow()
            .mapNotNull { it.data?.trailStatusChange?.toDomain() }
    }

    override fun observeHotelStatus(): Flow<Hotel> {
        return apolloClient.subscription(OnHotelStatusChangeSubscription())
            .toFlow()
            .mapNotNull { it.data?.hotelStatusChange?.toDomain() }
    }
}
