package com.example.genaitraining.ui.trails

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
import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus

@Composable
fun TrailsScreen(
    viewModel: TrailsViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TrailsEffect.ShowError -> {
                    // Handle error (e.g., show snackbar)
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
            items(state.trails) { trail ->
                TrailItem(
                    trail = trail,
                    onStatusChange = { newStatus ->
                        viewModel.handleIntent(TrailsIntent.UpdateTrailStatus(trail.id, newStatus))
                    }
                )
            }
        }
    }
}

@Composable
fun TrailItem(
    trail: Trail,
    onStatusChange: (TrailStatus) -> Unit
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
                Text(text = trail.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "Status: ${trail.status}", color = getStatusColor(trail.status))
                Text(text = "Difficulty: ${trail.difficulty}", style = MaterialTheme.typography.bodySmall)
            }
            
            Row {
                Button(onClick = { onStatusChange(TrailStatus.OPEN) }) { Text("Open") }
                Spacer(modifier = Modifier.width(4.dp))
                Button(onClick = { onStatusChange(TrailStatus.CLOSED) }) { Text("Close") }
            }
        }
    }
}

private fun getStatusColor(status: TrailStatus): Color = when (status) {
    TrailStatus.OPEN -> Color.Green
    TrailStatus.CLOSED -> Color.Red
}
