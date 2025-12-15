package com.dan.proyecto_final.data

import android.content.Context
import com.dan.proyecto_final.model.auth.AuthResponse
import com.dan.proyecto_final.model.auth.ClientRegisterRequest
import com.dan.proyecto_final.model.auth.CurrentUser
import com.dan.proyecto_final.model.auth.LoginRequest
import com.dan.proyecto_final.model.auth.WalkerRegisterRequest
import com.dan.proyecto_final.util.SessionManager

class AuthRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun clientLogin(context: Context, request: LoginRequest): Pair<AuthResponse, CurrentUser> {
        val loginRes = api.clientLogin(request)
        if (!loginRes.isSuccessful) {
            throw Exception("HTTP ${loginRes.code()}: ${loginRes.errorBody()?.string() ?: loginRes.message()}")
        }

        val authResponse = loginRes.body() ?: throw Exception("Respuesta vacía en login")

        val token = authResponse.finalToken
        if (token.isBlank()) throw Exception("Token vacío recibido del servidor")
        SessionManager(context).saveSession(token = token, role = "", userId = 0)

        val me = api.getCurrentUser()
        if (!me.isSuccessful) {
            throw Exception("HTTP ${me.code()}: ${me.errorBody()?.string() ?: me.message()}")
        }
        val currentUser = me.body() ?: throw Exception("Respuesta vacía en /me")

        return authResponse to currentUser
    }

    suspend fun walkerLogin(context: Context, request: LoginRequest): Pair<AuthResponse, CurrentUser> {
        val loginRes = api.walkerLogin(request)
        if (!loginRes.isSuccessful) {
            throw Exception("HTTP ${loginRes.code()}: ${loginRes.errorBody()?.string() ?: loginRes.message()}")
        }

        val authResponse = loginRes.body() ?: throw Exception("Respuesta vacía en login")

        val token = authResponse.finalToken
        if (token.isBlank()) throw Exception("Token vacío recibido del servidor")
        SessionManager(context).saveSession(token = token, role = "", userId = 0)

        val me = api.getCurrentUser()
        if (!me.isSuccessful) {
            throw Exception("HTTP ${me.code()}: ${me.errorBody()?.string() ?: me.message()}")
        }
        val currentUser = me.body() ?: throw Exception("Respuesta vacía en /me")

        return authResponse to currentUser
    }

    suspend fun clientRegister(request: ClientRegisterRequest) {
        val r = api.clientRegister(request)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string() ?: r.message()}")
    }

    suspend fun walkerRegister(request: WalkerRegisterRequest) {
        val r = api.walkerRegister(request)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string() ?: r.message()}")
    }
}
