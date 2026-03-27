package com.example.genaitraining.ui.hotels

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.model.HotelStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetHotelsUseCase
import com.example.genaitraining.domain.usecase.SetHotelStatusUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HotelsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val getHotelsUseCase = mockk<GetHotelsUseCase>()
    private val setHotelStatusUseCase = mockk<SetHotelStatusUseCase>()
    private val repository = mockk<SnowtoothRepository>()
    private val subscriptionFlow = MutableSharedFlow<Hotel>()
    private lateinit var viewModel: HotelsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeHotelStatus() } returns subscriptionFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadHotels success updates state`() = runTest {
        val hotels = listOf(Hotel("1", "Hotel 1", HotelStatus.OPEN))
        coEvery { getHotelsUseCase() } returns Result.success(hotels)

        viewModel = HotelsViewModel(getHotelsUseCase, setHotelStatusUseCase, repository)
        
        assertEquals(hotels, viewModel.state.value.hotels)
    }

    @Test
    fun `loadHotels failure updates error in state`() = runTest {
        coEvery { getHotelsUseCase() } returns Result.failure(Exception("Error"))

        viewModel = HotelsViewModel(getHotelsUseCase, setHotelStatusUseCase, repository)
        
        assertEquals("Error", viewModel.state.value.error)
    }

    @Test
    fun `updateHotelStatus success updates local state`() = runTest {
        val initialHotels = listOf(Hotel("1", "Hotel 1", HotelStatus.CLOSED))
        val updatedHotel = initialHotels[0].copy(status = HotelStatus.OPEN)
        
        coEvery { getHotelsUseCase() } returns Result.success(initialHotels)
        coEvery { setHotelStatusUseCase("1", HotelStatus.OPEN) } returns Result.success(updatedHotel)

        viewModel = HotelsViewModel(getHotelsUseCase, setHotelStatusUseCase, repository)
        viewModel.handleIntent(HotelsIntent.UpdateHotelStatus("1", HotelStatus.OPEN))
        
        assertEquals(HotelStatus.OPEN, viewModel.state.value.hotels[0].status)
    }

    @Test
    fun `subscription updates state`() = runTest {
        val initialHotels = listOf(Hotel("1", "Hotel 1", HotelStatus.CLOSED))
        coEvery { getHotelsUseCase() } returns Result.success(initialHotels)

        viewModel = HotelsViewModel(getHotelsUseCase, setHotelStatusUseCase, repository)

        val updatedHotel = initialHotels[0].copy(status = HotelStatus.OPEN)
        subscriptionFlow.emit(updatedHotel)

        assertEquals(HotelStatus.OPEN, viewModel.state.value.hotels[0].status)
    }
}
