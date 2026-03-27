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
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun `map GraphQL Lift to Domain Lift`() {
        val gqlLift = GetAllLiftsQuery.AllLift(
            id = "1",
            name = "Lift 1",
            status = GraphQLLiftStatus.OPEN,
            capacity = 4,
            night = true,
            elevationGain = 100
        )
        val domainLift = gqlLift.toDomain()
        assertEquals("1", domainLift.id)
        assertEquals("Lift 1", domainLift.name)
        assertEquals(LiftStatus.OPEN, domainLift.status)
        assertEquals(4, domainLift.capacity)
        assertEquals(true, domainLift.night)
        assertEquals(100, domainLift.elevationGain)
    }

    @Test
    fun `map GraphQL Trail to Domain Trail`() {
        val gqlTrail = GetAllTrailsQuery.AllTrail(
            id = "1",
            name = "Trail 1",
            status = GraphQLTrailStatus.OPEN,
            difficulty = "Expert",
            groomed = true,
            trees = false,
            night = true
        )
        val domainTrail = gqlTrail.toDomain()
        assertEquals("1", domainTrail.id)
        assertEquals(TrailStatus.OPEN, domainTrail.status)
    }

    @Test
    fun `map GraphQL Hotel to Domain Hotel`() {
        val gqlHotel = GetAllHotelsQuery.AllHotel(
            id = "1",
            name = "Hotel 1",
            status = GraphQLHotelStatus.OPEN
        )
        val domainHotel = gqlHotel.toDomain()
        assertEquals("1", domainHotel.id)
        assertEquals(HotelStatus.OPEN, domainHotel.status)
    }

    @Test
    fun `map LiftStatus to GraphQL`() {
        assertEquals(GraphQLLiftStatus.OPEN, LiftStatus.OPEN.toGraphQL())
        assertEquals(GraphQLLiftStatus.CLOSED, LiftStatus.CLOSED.toGraphQL())
        assertEquals(GraphQLLiftStatus.HOLD, LiftStatus.HOLD.toGraphQL())
    }

    @Test
    fun `map TrailStatus to GraphQL`() {
        assertEquals(GraphQLTrailStatus.OPEN, TrailStatus.OPEN.toGraphQL())
        assertEquals(GraphQLTrailStatus.CLOSED, TrailStatus.CLOSED.toGraphQL())
    }

    @Test
    fun `map Subscription Lift to Domain`() {
        val subLift = OnLiftStatusChangeSubscription.LiftStatusChange(
            id = "1",
            name = "Lift 1",
            status = GraphQLLiftStatus.CLOSED
        )
        val domainLift = subLift.toDomain()
        assertEquals("1", domainLift.id)
        assertEquals(LiftStatus.CLOSED, domainLift.status)
    }
}
