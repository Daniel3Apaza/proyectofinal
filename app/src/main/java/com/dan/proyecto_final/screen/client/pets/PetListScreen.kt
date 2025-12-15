package com.dan.proyecto_final.screen.client.pets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.vm.ClientPetsViewModel

@Composable
fun PetsListScreen(
    viewModel: ClientPetsViewModel = viewModel(),
    onBack: () -> Unit,
    onAddPet: () -> Unit,
    onOpenUserProfile: () -> Unit,
    onEditPet: (Pet) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = viewModel.uiState
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPets()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) { viewModel.loadPets() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mis mascotas",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onBack) { Text("Volver") }
            Spacer(Modifier.width(10.dp))
            Button(onClick = onOpenUserProfile) { Text("Usuario") }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onAddPet,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Agregar mascota") }

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(14.dp))

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.pets) { pet ->
                PetCard(
                    pet = pet,
                    onEdit = { onEditPet(pet) },
                    onDelete = {
                        viewModel.deletePet(pet.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun PetCard(
    pet: Pet,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE9E9EE))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color(0xFFBDBDC7), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                val url = pet.photoUrl?.takeIf { it.isNotBlank() }

                if (url != null) {
                    val finalUrl = "$url?t=${System.currentTimeMillis()}"
                    Image(
                        painter = rememberAsyncImagePainter(finalUrl),
                        contentDescription = "Foto mascota",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text("foto", color = Color.White)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = pet.type?.takeIf { it.isNotBlank() } ?: "-",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = pet.notes?.takeIf { it.isNotBlank() } ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = onEdit) { Text("Editar") }
                    Spacer(Modifier.width(10.dp))
                    Button(onClick = onDelete) { Text("Eliminar") }
                }
            }
        }
    }
}
