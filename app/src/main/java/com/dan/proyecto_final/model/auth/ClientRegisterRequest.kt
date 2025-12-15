package com.dan.proyecto_final.model.auth

data class ClientRegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)