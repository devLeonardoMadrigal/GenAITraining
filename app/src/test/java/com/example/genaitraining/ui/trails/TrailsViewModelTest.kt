package com.example.genaitraining.ui.trails

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetTrailsUseCase
import com.example.genaitraining.domain.usecase.SetTrailStatusUseCase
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
class TrailsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val getTrailsUseCase = mockk<GetTrailsUseCase>()
    private val setTrailStatusUseCase = mockk<SetTrailStatusUseCase>()
    private val repository = mockk<SnowtoothRepository>()
    private val subscriptionFlow = MutableSharedFlow<Trail>()
    private lateinit var viewModel: TrailsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeTrailStatus() } returns subscriptionFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadTrails success updates state`() = runTest {
        val trails = listOf(Trail("1", "Trail 1", TrailStatus.OPEN, "Blue", false, false, false))
        coEvery { getTrailsUseCase() } returns Result.success(trails)

        viewModel = TrailsViewModel(getTrailsUseCase, setTrailStatusUseCase, repository)
        
        assertEquals(trails, viewModel.state.value.trails)
    }

    @Test
    fun `loadTrails failure updates error in state`() = runTest {
        coEvery { getTrailsUseCase() } returns Result.failure(Exception("Error"))

        viewModel = TrailsViewModel(getTrailsUseCase, setTrailStatusUseCase, repository)
        
        assertEquals("Error", viewModel.state.value.error)
    }

    @Test
    fun `updateTrailStatus success updates local state`() = runTest {
        val initialTrails = listOf(Trail("1", "Trail 1", TrailStatus.CLOSED, "Blue", false, false, false))
        val updatedTrail = initialTrails[0].copy(status = TrailStatus.OPEN)
        
        coEvery { getTrailsUseCase() } returns Result.success(initialTrails)
        coEvery { setTrailStatusUseCase("1", TrailStatus.OPEN) } returns Result.success(updatedTrail)

        viewModel = TrailsViewModel(getTrailsUseCase, setTrailStatusUseCase, repository)
        viewModel.handleIntent(TrailsIntent.UpdateTrailStatus("1", TrailStatus.OPEN))
        
        assertEquals(TrailStatus.OPEN, viewModel.state.value.trails[0].status)
    }

    @Test
    fun `subscription updates state`() = runTest {
        val initialTrails = listOf(Trail("1", "Trail 1", TrailStatus.CLOSED, "Blue", false, false, false))
        coEvery { getTrailsUseCase() } returns Result.success(initialTrails)

        viewModel = TrailsViewModel(getTrailsUseCase, setTrailStatusUseCase, repository)

        val updatedTrail = initialTrails[0].copy(status = TrailStatus.OPEN)
        subscriptionFlow.emit(updatedTrail)

        assertEquals(TrailStatus.OPEN, viewModel.state.value.trails[0].status)
    }
}
