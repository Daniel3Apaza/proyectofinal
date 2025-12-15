package com.dan.proyecto_final.model.auth


data class CurrentUser(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String? = null
)
