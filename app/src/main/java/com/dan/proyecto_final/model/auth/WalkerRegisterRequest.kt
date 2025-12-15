package com.dan.proyecto_final.model.auth

import com.google.gson.annotations.SerializedName

data class WalkerRegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("price_hour")
    val priceHour: String
)

