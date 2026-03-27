package com.example.genaitraining.ui.lifts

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
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus

@Composable
fun LiftsScreen(
    viewModel: LiftsViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LiftsEffect.ShowError -> {
                    // Show snackbar or toast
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
            items(state.lifts) { lift ->
                LiftItem(
                    lift = lift,
                    onStatusChange = { newStatus ->
                        viewModel.handleIntent(LiftsIntent.RefreshLiftStatus(lift.id, newStatus))
                    }
                )
            }
        }
    }
}

@Composable
fun LiftItem(
    lift: Lift,
    onStatusChange: (LiftStatus) -> Unit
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
                Text(text = lift.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "Status: ${lift.status}", color = getStatusColor(lift.status))
            }
            
            Row {
                Button(onClick = { onStatusChange(LiftStatus.OPEN) }) { Text("Open") }
                Spacer(modifier = Modifier.width(4.dp))
                Button(onClick = { onStatusChange(LiftStatus.CLOSED) }) { Text("Close") }
            }
        }
    }
}

private fun getStatusColor(status: LiftStatus): Color = when (status) {
    LiftStatus.OPEN -> Color.Green
    LiftStatus.CLOSED -> Color.Red
    LiftStatus.HOLD -> Color.Yellow
}
