package com.dan.proyecto_final.model.auth

data class LoginRequest(
    val email: String,
    val password: String
)