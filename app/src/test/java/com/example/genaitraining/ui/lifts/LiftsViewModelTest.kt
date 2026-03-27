package com.example.genaitraining.ui.lifts

import app.cash.turbine.test
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.SnowtoothRepository
import com.example.genaitraining.domain.usecase.GetLiftsUseCase
import com.example.genaitraining.domain.usecase.SetLiftStatusUseCase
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
class LiftsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val getLiftsUseCase = mockk<GetLiftsUseCase>()
    private val setLiftStatusUseCase = mockk<SetLiftStatusUseCase>()
    private val repository = mockk<SnowtoothRepository>()
    private val subscriptionFlow = MutableSharedFlow<Lift>()
    private lateinit var viewModel: LiftsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeLiftStatus() } returns subscriptionFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadLifts success updates state`() = runTest {
        val lifts = listOf(Lift("1", "Lift 1", LiftStatus.OPEN, 0, false, 0))
        coEvery { getLiftsUseCase() } returns Result.success(lifts)

        viewModel = LiftsViewModel(getLiftsUseCase, setLiftStatusUseCase, repository)
        
        assertEquals(lifts, viewModel.state.value.lifts)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `loadLifts failure updates error in state`() = runTest {
        coEvery { getLiftsUseCase() } returns Result.failure(Exception("Error"))

        viewModel = LiftsViewModel(getLiftsUseCase, setLiftStatusUseCase, repository)
        
        assertEquals("Error", viewModel.state.value.error)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `updateLiftStatus success updates local state`() = runTest {
        val initialLifts = listOf(Lift("1", "Lift 1", LiftStatus.CLOSED, 0, false, 0))
        val updatedLift = initialLifts[0].copy(status = LiftStatus.OPEN)
        
        coEvery { getLiftsUseCase() } returns Result.success(initialLifts)
        coEvery { setLiftStatusUseCase("1", LiftStatus.OPEN) } returns Result.success(updatedLift)

        viewModel = LiftsViewModel(getLiftsUseCase, setLiftStatusUseCase, repository)
        viewModel.handleIntent(LiftsIntent.RefreshLiftStatus("1", LiftStatus.OPEN))
        
        assertEquals(LiftStatus.OPEN, viewModel.state.value.lifts[0].status)
    }

    @Test
    fun `subscription updates state`() = runTest {
        val initialLifts = listOf(Lift("1", "Lift 1", LiftStatus.CLOSED, 0, false, 0))
        coEvery { getLiftsUseCase() } returns Result.success(initialLifts)

        viewModel = LiftsViewModel(getLiftsUseCase, setLiftStatusUseCase, repository)

        val updatedLift = initialLifts[0].copy(status = LiftStatus.HOLD)
        subscriptionFlow.emit(updatedLift)

        assertEquals(LiftStatus.HOLD, viewModel.state.value.lifts[0].status)
    }
}
