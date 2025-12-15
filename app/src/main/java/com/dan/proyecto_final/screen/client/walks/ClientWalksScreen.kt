package com.dan.proyecto_final.screen.client.walks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dan.proyecto_final.model.walk.Walk
import com.dan.proyecto_final.vm.ClientWalksViewModel

@Composable
fun ClientWalksScreen(
    modifier: Modifier = Modifier,
    viewModel: ClientWalksViewModel = viewModel(),
    onBack: () -> Unit,
    onNewWalk: () -> Unit,
    onWalkClick: (Int) -> Unit
) {
    val state = viewModel.uiState
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { viewModel.loadWalks() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mis paseos",
                style = MaterialTheme.typography.headlineSmall
            )

            Button(onClick = onBack) { Text("Volver") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNewWalk,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Solicitar nuevo paseo")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TabRow(selectedTabIndex = selectedTabIndex) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Actuales") }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("Historial") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.errorMessage != null -> {
                Text(
                    text = state.errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                val list = if (selectedTabIndex == 0) state.currentWalks else state.historyWalks

                if (list.isEmpty()) {
                    Text("No hay paseos en esta sección.")
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(list) { walk ->
                            WalkItem(
                                walk = walk,
                                onClick = { onWalkClick(walk.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkItem(
    walk: Walk,
    onClick: () -> Unit
) {
    val petName = walk.pet?.name ?: "Mascota"
    val dateText = walk.date ?: "-"
    val hourText = walk.hour ?: "-"
    val duration = walk.durationMinutes ?: 0

    val walkerText = walk.walkerId?.let { "ID: $it" } ?: "Sin asignar"

    val status = walk.status.normalizeStatus()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = petName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fecha: $dateText  Hora: $hourText",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Duración: $duration min",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Paseador: $walkerText",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Estado: ${status.toReadableText()}",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** Normaliza status String? */
private fun String?.normalizeStatus(): String {
    return this?.trim()?.uppercase() ?: "UNKNOWN"
}

/** Traduce status String */
private fun String.toReadableText(): String = when (this) {
    "PENDING" -> "Pendiente"
    "ACCEPTED" -> "Aceptado"
    "REJECTED" -> "Rechazado"
    "ONGOING" -> "En curso"
    "FINISHED" -> "Finalizado"
    else -> "Desconocido"
}
