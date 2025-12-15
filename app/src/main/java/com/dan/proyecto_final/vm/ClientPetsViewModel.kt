package com.dan.proyecto_final.vm

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dan.proyecto_final.data.ClientRepository
import com.dan.proyecto_final.model.pet.CreatePetBody
import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.model.user.FileUtils
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

data class PetsUiState(
    val isLoading: Boolean = false,
    val pets: List<Pet> = emptyList(),
    val errorMessage: String? = null
)

class ClientPetsViewModel(
    private val repository: ClientRepository = ClientRepository()
) : ViewModel() {

    var uiState by mutableStateOf(PetsUiState())
        private set

    fun loadPets() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val list = repository.getPets()
                uiState = uiState.copy(isLoading = false, pets = list)
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, errorMessage = e.message ?: "Error cargando mascotas")
            }
        }
    }

    fun createPet(name: String, type: String, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.createPet(
                    CreatePetBody(
                        name = name,
                        type = type,
                        notes = notes
                    )
                )
                loadPets()
                onDone()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error creando mascota")
            }
        }
    }

    fun updatePet(id: Int, name: String, type: String, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.updatePet(
                    id,
                    CreatePetBody(
                        name = name,
                        type = type,
                        notes = notes
                    )
                )
                loadPets()
                onDone()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error actualizando mascota")
            }
        }
    }

    fun deletePet(id: Int) {
        viewModelScope.launch {
            try {
                repository.deletePet(id)
                loadPets()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error eliminando mascota")
            }
        }
    }

    fun uploadPetPhoto(context: Context, petId: Int, uri: Uri, onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                val file = FileUtils.getFileFromUri(context, uri)
                val body = file.asRequestBody("image/*".toMediaType())

                val part = MultipartBody.Part.createFormData(
                    name = "photo",
                    filename = file.name,
                    body = body
                )

                repository.uploadPetPhoto(petId, part)
                loadPets()
                onDone()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error subiendo foto")
            }
        }
    }
}
