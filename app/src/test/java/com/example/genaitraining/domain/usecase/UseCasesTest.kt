package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.*
import com.example.genaitraining.domain.repository.SnowtoothRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    private val repository = mockk<SnowtoothRepository>()

    @Test
    fun `GetLiftsUseCase returns success`() = runTest {
        val lifts = listOf(Lift("1", "L1", LiftStatus.OPEN, 0, false, 0))
        coEvery { repository.getLifts() } returns lifts
        val useCase = GetLiftsUseCase(repository)
        val result = useCase()
        assertTrue(result.isSuccess)
        assertEquals(lifts, result.getOrNull())
    }

    @Test
    fun `SetLiftStatusUseCase returns success`() = runTest {
        val lift = Lift("1", "L1", LiftStatus.CLOSED, 0, false, 0)
        coEvery { repository.setLiftStatus("1", LiftStatus.CLOSED) } returns lift
        val useCase = SetLiftStatusUseCase(repository)
        val result = useCase("1", LiftStatus.CLOSED)
        assertTrue(result.isSuccess)
        assertEquals(lift, result.getOrNull())
    }

    @Test
    fun `GetTrailsUseCase returns success`() = runTest {
        val trails = listOf(Trail("1", "T1", TrailStatus.OPEN, "D", false, false, false))
        coEvery { repository.getTrails() } returns trails
        val useCase = GetTrailsUseCase(repository)
        val result = useCase()
        assertTrue(result.isSuccess)
        assertEquals(trails, result.getOrNull())
    }

    @Test
    fun `SetTrailStatusUseCase returns success`() = runTest {
        val trail = Trail("1", "T1", TrailStatus.CLOSED, "D", false, false, false)
        coEvery { repository.setTrailStatus("1", TrailStatus.CLOSED) } returns trail
        val useCase = SetTrailStatusUseCase(repository)
        val result = useCase("1", TrailStatus.CLOSED)
        assertTrue(result.isSuccess)
        assertEquals(trail, result.getOrNull())
    }

    @Test
    fun `GetHotelsUseCase returns success`() = runTest {
        val hotels = listOf(Hotel("1", "H1", HotelStatus.OPEN))
        coEvery { repository.getHotels() } returns hotels
        val useCase = GetHotelsUseCase(repository)
        val result = useCase()
        assertTrue(result.isSuccess)
        assertEquals(hotels, result.getOrNull())
    }

    @Test
    fun `SetHotelStatusUseCase returns success`() = runTest {
        val hotel = Hotel("1", "H1", HotelStatus.CLOSED)
        coEvery { repository.setHotelStatus("1", HotelStatus.CLOSED) } returns hotel
        val useCase = SetHotelStatusUseCase(repository)
        val result = useCase("1", HotelStatus.CLOSED)
        assertTrue(result.isSuccess)
        assertEquals(hotel, result.getOrNull())
    }
}
