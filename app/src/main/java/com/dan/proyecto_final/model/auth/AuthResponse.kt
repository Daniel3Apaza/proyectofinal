package com.dan.proyecto_final.model.auth

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("token")
    val tokenRaw: String? = null,

    @SerializedName("token_type")
    val tokenType: String? = null
) {
    val finalToken: String
        get() = accessToken ?: tokenRaw
        ?: throw IllegalStateException("Token no recibido")
}
