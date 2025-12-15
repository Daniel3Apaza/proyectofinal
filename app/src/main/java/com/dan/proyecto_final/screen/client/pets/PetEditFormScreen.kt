package com.dan.proyecto_final.screen.client.pets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.vm.ClientPetsViewModel

@Composable
fun PetEditFormScreen(
    viewModel: ClientPetsViewModel = viewModel(),
    petId: Int,
    onSaveSuccess: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState = viewModel.uiState

    val pet: Pet? = uiState.pets.firstOrNull { it.id == petId }

    var name by remember(petId, pet) { mutableStateOf(pet?.name ?: "") }
    var type by remember(petId, pet) { mutableStateOf(pet?.type ?: "") }
    var notes by remember(petId, pet) { mutableStateOf(pet?.notes ?: "") }

    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        photoUri = uri
    }

    LaunchedEffect(Unit) {
        if (uiState.pets.isEmpty()) viewModel.loadPets()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Editar mascota", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    photoUri != null -> {
                        Image(
                            painter = rememberAsyncImagePainter(photoUri),
                            contentDescription = "Foto mascota",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else -> Text("Subir foto", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (pet == null && !uiState.isLoading) {
                Text(
                    text = "No se encontró la mascota (id=$petId). Vuelve y recarga.",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onCancel) { Text("Volver") }
                return@Column
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                label = { Text("Especie (Perro, Gato)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notas (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = onCancel) { Text("Cancelar") }

                Button(
                    onClick = {
                        viewModel.updatePet(
                            id = petId,
                            name = name,
                            type = type,
                            notes = notes
                        ) {
                            val uri = photoUri
                            if (uri != null) {
                                viewModel.uploadPetPhoto(
                                    context = context,
                                    petId = petId,
                                    uri = uri
                                ) {
                                    onSaveSuccess()
                                }
                            } else {
                                onSaveSuccess()
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
