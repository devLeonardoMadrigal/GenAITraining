package com.example.genaitraining.ui.hotels

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.model.HotelStatus

@Composable
fun HotelsScreen(
    viewModel: HotelsViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HotelsEffect.ShowError -> {
                    // Handle error
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.hotels) { hotel ->
                HotelItem(
                    hotel = hotel,
                    onStatusChange = { newStatus ->
                        viewModel.handleIntent(HotelsIntent.UpdateHotelStatus(hotel.id, newStatus))
                    }
                )
            }
        }
    }
}

@Composable
fun HotelItem(
    hotel: Hotel,
    onStatusChange: (HotelStatus) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = hotel.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "Status: ${hotel.status}", color = getStatusColor(hotel.status))
            }
            
            Row {
                Button(onClick = { onStatusChange(HotelStatus.OPEN) }) { Text("Open") }
                Spacer(modifier = Modifier.width(4.dp))
                Button(onClick = { onStatusChange(HotelStatus.CLOSED) }) { Text("Close") }
            }
        }
    }
}

private fun getStatusColor(status: HotelStatus): Color = when (status) {
    HotelStatus.OPEN -> Color.Green
    HotelStatus.CLOSED -> Color.Red
}
