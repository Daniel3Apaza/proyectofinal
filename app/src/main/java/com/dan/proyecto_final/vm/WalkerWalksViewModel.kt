package com.dan.proyecto_final.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dan.proyecto_final.data.WalkerRepository
import com.dan.proyecto_final.model.walk.Walk
import com.dan.proyecto_final.util.normalizeWalkStatus
import kotlinx.coroutines.launch

data class WalkerWalksUiState(
    val isLoading: Boolean = false,
    val pending: List<Walk> = emptyList(),
    val accepted: List<Walk> = emptyList(),
    val history: List<Walk> = emptyList(),
    val errorMessage: String? = null
)

class WalkerWalksViewModel : ViewModel() {

    private val repository = WalkerRepository()

    var uiState by mutableStateOf(WalkerWalksUiState())
        private set

    fun loadWalks() {
        viewModelScope.launch {
            try {
                uiState = uiState.copy(isLoading = true, errorMessage = null)

                val me = repository.getMe()
                val myId = me.id

                val pendingRaw = repository.getPendingWalks()
                val acceptedRaw = repository.getAcceptedWalks()

                fun isMine(w: Walk): Boolean {
                    val wid = w.walker?.id ?: w.walkerId
                    return wid == myId
                }

                val pendingMine = pendingRaw.filter(::isMine)
                val acceptedMine = acceptedRaw.filter(::isMine)

                val pending = pendingMine.filter {
                    it.status.normalizeWalkStatus() == "PENDING"
                }

                val inProgress = acceptedMine.filter {
                    it.status.normalizeWalkStatus() in listOf("ACCEPTED", "ONGOING", "IN_PROGRESS", "STARTED")
                }

                val history = acceptedMine.filter {
                    it.status.normalizeWalkStatus() in listOf(
                        "DONE", "COMPLETED", "FINISHED", "CANCELED", "CANCELLED", "REJECTED"
                    )
                }

                uiState = uiState.copy(
                    isLoading = false,
                    pending = pending,
                    accepted = inProgress,
                    history = history
                )

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error cargando paseos"
                )
            }
        }
    }

    fun loadWalkDetail(id: Int, onDone: (Walk) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val walk = repository.getWalkById(id)
                onDone(walk)
            } catch (e: Exception) {
                onError(e.message ?: "Error al cargar detalle")
            }
        }
    }

    private fun findWalkById(id: Int): Walk? {
        return (uiState.pending + uiState.accepted + uiState.history).firstOrNull { it.id == id }
    }

    private fun setError(msg: String) {
        uiState = uiState.copy(errorMessage = msg)
    }

    fun acceptWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)

            val status = findWalkById(id)?.status.normalizeWalkStatus()
            if (status != null && status != "PENDING") {
                setError("Este paseo ya no está en estado PENDIENTE (estado actual: $status). Refresca la lista.")
                return@launch
            }

            try {
                repository.acceptWalk(id)
                loadWalks()
            } catch (e: Exception) {
                setError(e.message ?: "Error al aceptar paseo")
            }
        }
    }

    fun rejectWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)

            val status = findWalkById(id)?.status.normalizeWalkStatus()
            if (status != null && status != "PENDING") {
                setError("Solo puedes rechazar paseos PENDIENTES (estado actual: $status). Refresca la lista.")
                return@launch
            }

            try {
                repository.rejectWalk(id)
                loadWalks()
            } catch (e: Exception) {
                setError(e.message ?: "Error al rechazar paseo")
            }
        }
    }

    fun startWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)

            val status = findWalkById(id)?.status.normalizeWalkStatus()
            if (status != null && status != "ACCEPTED") {
                setError("Solo puedes iniciar un paseo ACEPTADO (estado actual: $status). Refresca la lista.")
                return@launch
            }

            try {
                repository.startWalk(id)
                loadWalks()
            } catch (e: Exception) {
                setError(e.message ?: "Error al iniciar paseo")
            }
        }
    }

    fun endWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)

            val status = findWalkById(id)?.status.normalizeWalkStatus()
            if (status != null && status !in listOf("ONGOING", "IN_PROGRESS", "STARTED")) {
                setError("Solo puedes finalizar un paseo EN CURSO (estado actual: $status). Refresca la lista.")
                return@launch
            }

            try {
                repository.endWalk(id)
                loadWalks()
            } catch (e: Exception) {
                setError(e.message ?: "Error al finalizar paseo")
            }
        }
    }
}
