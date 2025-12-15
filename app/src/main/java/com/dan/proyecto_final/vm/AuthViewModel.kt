package com.dan.proyecto_final.vm

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dan.proyecto_final.data.AuthRepository
import com.dan.proyecto_final.model.auth.LoginRequest
import com.dan.proyecto_final.model.auth.ClientRegisterRequest
import com.dan.proyecto_final.model.auth.WalkerRegisterRequest
import com.dan.proyecto_final.util.SessionManager
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val priceHour: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    var registerState by mutableStateOf(RegisterUiState())
        private set


    fun onEmailChange(newEmail: String) {
        uiState = uiState.copy(
            email = newEmail,
            errorMessage = null
        )
    }

    fun onPasswordChange(newPassword: String) {
        uiState = uiState.copy(
            password = newPassword,
            errorMessage = null
        )
    }
    fun loginClient(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val email = uiState.email.trim()
        val password = uiState.password.trim()

        if (email.isEmpty() || password.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Por favor, completa todos los campos.")
            return
        }

        viewModelScope.launch {
            try {
                uiState = uiState.copy(isLoading = true, errorMessage = null)

                val request = LoginRequest(email = email, password = password)

                val (response, currentUser) = authRepository.clientLogin(context, request)

                val token = response.finalToken
                if (token.isBlank()) throw Exception("Token vacío recibido del servidor")

                val sessionManager = SessionManager(context)
                sessionManager.clearSession()
                sessionManager.saveSession(
                    token = token,
                    role = currentUser.role,
                    userId = currentUser.id
                )

                uiState = uiState.copy(isLoading = false)
                onSuccess()

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error al iniciar sesión"
                )
            }
        }
    }





    fun loginWalker(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val email = uiState.email.trim()
        val password = uiState.password.trim()

        if (email.isEmpty() || password.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Por favor, completa todos los campos.")
            return
        }

        viewModelScope.launch {
            try {
                uiState = uiState.copy(isLoading = true, errorMessage = null)

                val request = LoginRequest(email = email, password = password)

                val (response, currentUser) = authRepository.walkerLogin(context, request)

                val token = response.finalToken
                if (token.isBlank()) throw Exception("Token vacío recibido del servidor")

                val sessionManager = SessionManager(context)
                sessionManager.clearSession()
                sessionManager.saveSession(
                    token = token,
                    role = currentUser.role,
                    userId = currentUser.id
                )

                uiState = uiState.copy(isLoading = false)
                onSuccess()

            } catch (e: Exception) {
                val msg = when (e) {
                    is HttpException -> {
                        if (e.code() == 401) "Correo o contraseña incorrectos."
                        else "Error al iniciar sesión (código ${e.code()})."
                    }
                    else -> e.message ?: "Error al iniciar sesión"
                }
                uiState = uiState.copy(isLoading = false, errorMessage = msg)
            }
        }
    }






    fun onRegisterNameChange(newName: String) {
        registerState = registerState.copy(
            name = newName,
            errorMessage = null
        )
    }

    fun onRegisterEmailChange(newEmail: String) {
        registerState = registerState.copy(
            email = newEmail,
            errorMessage = null
        )
    }

    fun onRegisterPasswordChange(newPassword: String) {
        registerState = registerState.copy(
            password = newPassword,
            errorMessage = null
        )
    }

    fun onRegisterConfirmPasswordChange(newPassword: String) {
        registerState = registerState.copy(
            confirmPassword = newPassword,
            errorMessage = null
        )
    }

    fun onRegisterPriceHourChange(newPrice: String) {
        registerState = registerState.copy(
            priceHour = newPrice,
            errorMessage = null
        )
    }

    private fun validateClientRegisterFields(): Boolean {
        val name = registerState.name.trim()
        val email = registerState.email.trim()
        val password = registerState.password.trim()
        val confirmPassword = registerState.confirmPassword.trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            registerState = registerState.copy(
                errorMessage = "Por favor, completa todos los campos."
            )
            return false
        }

        if (password.length < 6) {
            registerState = registerState.copy(
                errorMessage = "La contraseña debe tener al menos 6 caracteres."
            )
            return false
        }

        if (password != confirmPassword) {
            registerState = registerState.copy(
                errorMessage = "Las contraseñas no coinciden."
            )
            return false
        }

        return true
    }

    private fun validateWalkerRegisterFields(): Boolean {
        if (!validateClientRegisterFields()) return false

        val price = registerState.priceHour.trim()
        if (price.isEmpty()) {
            registerState = registerState.copy(
                errorMessage = "Ingresa tu precio por hora."
            )
            return false
        }
        return true
    }
    fun registerClient(
        onSuccess: () -> Unit
    ) {
        if (!validateClientRegisterFields()) return

        val name = registerState.name.trim()
        val email = registerState.email.trim()
        val password = registerState.password.trim()

        viewModelScope.launch {
            try {
                registerState = registerState.copy(isLoading = true, errorMessage = null)

                val request = ClientRegisterRequest(
                    name = name,
                    email = email,
                    password = password
                )
                authRepository.clientRegister(request)

                registerState = registerState.copy(isLoading = false)
                onSuccess()

            } catch (e: Exception) {
                val msg = when (e) {
                    is HttpException -> "Error al registrar (código ${e.code()})."
                    else -> e.message ?: "Error al registrar"
                }
                registerState = registerState.copy(
                    isLoading = false,
                    errorMessage = msg
                )
            }
        }
    }

    fun registerWalker(
        onSuccess: () -> Unit
    ) {
        if (!validateWalkerRegisterFields()) return

        val name = registerState.name.trim()
        val email = registerState.email.trim()
        val password = registerState.password.trim()
        val priceHour = registerState.priceHour.trim()

        viewModelScope.launch {
            try {
                registerState = registerState.copy(isLoading = true, errorMessage = null)

                val request = WalkerRegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    priceHour = priceHour
                )
                authRepository.walkerRegister(request)

                registerState = registerState.copy(isLoading = false)
                onSuccess()

            } catch (e: Exception) {
                val msg = when (e) {
                    is HttpException -> "Error al registrar paseador (código ${e.code()})."
                    else -> e.message ?: "Error al registrar paseador"
                }
                registerState = registerState.copy(
                    isLoading = false,
                    errorMessage = msg
                )
            }
        }
    }
}
