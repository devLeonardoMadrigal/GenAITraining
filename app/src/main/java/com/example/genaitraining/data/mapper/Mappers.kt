package com.example.genaitraining.data.mapper

import com.example.genaitraining.GetAllHotelsQuery
import com.example.genaitraining.GetAllLiftsQuery
import com.example.genaitraining.GetAllTrailsQuery
import com.example.genaitraining.OnHotelStatusChangeSubscription
import com.example.genaitraining.OnLiftStatusChangeSubscription
import com.example.genaitraining.OnTrailStatusChangeSubscription
import com.example.genaitraining.domain.model.*
import com.example.genaitraining.type.HotelStatus as GraphQLHotelStatus
import com.example.genaitraining.type.LiftStatus as GraphQLLiftStatus
import com.example.genaitraining.type.TrailStatus as GraphQLTrailStatus

fun GetAllLiftsQuery.AllLift.toDomain(): Lift = Lift(
    id = id,
    name = name,
    status = status?.toDomain() ?: LiftStatus.CLOSED,
    capacity = capacity,
    night = night,
    elevationGain = elevationGain
)

fun GetAllTrailsQuery.AllTrail.toDomain(): Trail = Trail(
    id = id,
    name = name,
    status = status?.toDomain() ?: TrailStatus.CLOSED,
    difficulty = difficulty,
    groomed = groomed,
    trees = trees,
    night = night
)

fun GetAllHotelsQuery.AllHotel.toDomain(): Hotel = Hotel(
    id = id,
    name = name,
    status = status?.toDomain() ?: HotelStatus.CLOSED
)

fun GraphQLLiftStatus.toDomain(): LiftStatus = when (this) {
    GraphQLLiftStatus.OPEN -> LiftStatus.OPEN
    GraphQLLiftStatus.CLOSED -> LiftStatus.CLOSED
    GraphQLLiftStatus.HOLD -> LiftStatus.HOLD
    else -> LiftStatus.CLOSED
}

fun GraphQLTrailStatus.toDomain(): TrailStatus = when (this) {
    GraphQLTrailStatus.OPEN -> TrailStatus.OPEN
    GraphQLTrailStatus.CLOSED -> TrailStatus.CLOSED
    else -> TrailStatus.CLOSED
}

fun GraphQLHotelStatus.toDomain(): HotelStatus = when (this) {
    GraphQLHotelStatus.OPEN -> HotelStatus.OPEN
    GraphQLHotelStatus.CLOSED -> HotelStatus.CLOSED
    else -> HotelStatus.CLOSED
}

fun LiftStatus.toGraphQL(): GraphQLLiftStatus = when (this) {
    LiftStatus.OPEN -> GraphQLLiftStatus.OPEN
    LiftStatus.CLOSED -> GraphQLLiftStatus.CLOSED
    LiftStatus.HOLD -> GraphQLLiftStatus.HOLD
}

fun TrailStatus.toGraphQL(): GraphQLTrailStatus = when (this) {
    TrailStatus.OPEN -> GraphQLTrailStatus.OPEN
    TrailStatus.CLOSED -> GraphQLTrailStatus.CLOSED
}

fun HotelStatus.toGraphQL(): GraphQLHotelStatus = when (this) {
    HotelStatus.OPEN -> GraphQLHotelStatus.OPEN
    HotelStatus.CLOSED -> GraphQLHotelStatus.CLOSED
}

fun OnLiftStatusChangeSubscription.LiftStatusChange.toDomain(): Lift = Lift(
    id = id,
    name = name ?: "",
    status = status?.toDomain() ?: LiftStatus.CLOSED,
    capacity = 0,
    night = false,
    elevationGain = 0
)

fun OnTrailStatusChangeSubscription.TrailStatusChange.toDomain(): Trail = Trail(
    id = id,
    name = name ?: "",
    status = status?.toDomain() ?: TrailStatus.CLOSED,
    difficulty = "",
    groomed = false,
    trees = false,
    night = false
)

fun OnHotelStatusChangeSubscription.HotelStatusChange.toDomain(): Hotel = Hotel(
    id = id,
    name = name ?: "",
    status = status?.toDomain() ?: HotelStatus.CLOSED
)
