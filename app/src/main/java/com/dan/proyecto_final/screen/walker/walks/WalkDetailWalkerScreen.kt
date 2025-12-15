package com.dan.proyecto_final.screen.walker.walks

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dan.proyecto_final.model.walk.Walk
import com.dan.proyecto_final.util.normalizeWalkStatus
import com.dan.proyecto_final.util.walkStatusLabel
import com.dan.proyecto_final.vm.WalkerWalksViewModel

@Composable
fun WalkDetailWalkerScreen(
    modifier: Modifier = Modifier,
    viewModel: WalkerWalksViewModel,
    walkId: Int,
    onBack: () -> Unit
) {
    val state = viewModel.uiState

    val cachedWalk = (state.pending + state.accepted + state.history).find { w -> w.id == walkId }

    var walkFromApi by remember { mutableStateOf<Walk?>(null) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(walkId) {
        detailError = null
        walkFromApi = null

        if (state.pending.isEmpty() && state.accepted.isEmpty() && state.history.isEmpty()) {
            viewModel.loadWalks()
        }

        if (cachedWalk == null) {
            isLoadingDetail = true
            viewModel.loadWalkDetail(
                id = walkId,
                onDone = { walk ->
                    walkFromApi = walk
                    isLoadingDetail = false
                },
                onError = { msg ->
                    detailError = msg
                    isLoadingDetail = false
                }
            )
        }
    }

    val walk = cachedWalk ?: walkFromApi

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Detalle del paseo (Paseador)", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = onBack) { Text("Volver") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoadingDetail) {
                CircularProgressIndicator()
                return@Column
            }

            if (detailError != null) {
                Text(detailError ?: "Error", color = MaterialTheme.colorScheme.error)
                return@Column
            }

            if (walk == null) {
                Text("No se encontró el paseo.", color = MaterialTheme.colorScheme.error)
                return@Column
            }

            val petName = walk.pet?.name ?: "Mascota"
            val dateText = walk.date ?: "-"
            val hourText = walk.hour ?: "-"
            val duration = walk.durationMinutes ?: 0
            val statusNorm = walk.status.normalizeWalkStatus()

            Text("Mascota: $petName", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))

            Text("Fecha: $dateText")
            Text("Hora: $hourText")
            Text("Duración: $duration minutos")
            Spacer(modifier = Modifier.height(6.dp))

            Text("Estado: ${statusNorm.walkStatusLabel()}")
            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            Text("Fotos: ${walk.photos.size}", style = MaterialTheme.typography.titleSmall)
            if (walk.photos.isEmpty()) Text("Aún no hay fotos.")

            Spacer(modifier = Modifier.height(16.dp))

            when (statusNorm) {
                "PENDING" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.acceptWalk(walk.id) }) { Text("Aceptar") }
                        OutlinedButton(onClick = { viewModel.rejectWalk(walk.id) }) { Text("Rechazar") }
                    }
                }
                "ACCEPTED" -> Button(onClick = { viewModel.startWalk(walk.id) }) { Text("Iniciar paseo") }
                "ONGOING", "IN_PROGRESS", "STARTED" -> Button(onClick = { viewModel.endWalk(walk.id) }) { Text("Finalizar paseo") }
                else -> Text("Este paseo ya no tiene acciones.", style = MaterialTheme.typography.bodySmall)
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = state.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
