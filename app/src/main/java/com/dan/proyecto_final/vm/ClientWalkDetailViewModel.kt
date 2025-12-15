package com.dan.proyecto_final.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dan.proyecto_final.data.ClientRepository
import com.dan.proyecto_final.model.walk.Walk
import kotlinx.coroutines.launch

data class WalkDetailUiState(
    val isLoading: Boolean = false,
    val walk: Walk? = null,
    val errorMessage: String? = null
)

class ClientWalkDetailViewModel(
    private val repo: ClientRepository = ClientRepository()
) : ViewModel() {

    var uiState by mutableStateOf(WalkDetailUiState())
        private set

    fun loadWalk(id: Int) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val walk = repo.getWalkById(id)
                uiState = uiState.copy(isLoading = false, walk = walk)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error al cargar paseo"
                )
            }
        }
    }
}
