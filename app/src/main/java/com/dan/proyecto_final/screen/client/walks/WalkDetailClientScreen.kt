package com.dan.proyecto_final.screen.client.walks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dan.proyecto_final.util.normalizeWalkStatus
import com.dan.proyecto_final.util.walkStatusLabel
import com.dan.proyecto_final.vm.ClientWalkDetailViewModel

@Composable
fun WalkDetailClientScreen(
    walkId: Int,
    onBack: () -> Unit,
    viewModel: ClientWalkDetailViewModel = viewModel()
) {
    val state = viewModel.uiState

    LaunchedEffect(walkId) {
        viewModel.loadWalk(walkId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onBack) { Text("Volver") }
        Spacer(Modifier.height(12.dp))

        when {
            state.isLoading -> CircularProgressIndicator()

            state.errorMessage != null ->
                Text(state.errorMessage ?: "Error", color = MaterialTheme.colorScheme.error)

            state.walk != null -> {
                val w = state.walk!!

                val petName = w.pet?.name ?: "Mascota"
                val dateText = w.date ?: "-"
                val hourText = w.hour ?: "-"
                val duration = w.durationMinutes ?: 0
                val statusLabel = w.status.normalizeWalkStatus().walkStatusLabel()

                Text("Paseo #${w.id}", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))

                Text("Mascota: $petName")
                Text("Fecha: $dateText $hourText")
                Text("Duración: $duration min")
                Text("Estado: $statusLabel")

                Spacer(Modifier.height(12.dp))

                val routeSize = w.route.size
                Text("Puntos GPS registrados: $routeSize")
            }
        }
    }
}
