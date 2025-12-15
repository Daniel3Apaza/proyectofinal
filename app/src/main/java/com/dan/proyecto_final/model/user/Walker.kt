package com.dan.proyecto_final.model.user

import com.google.gson.annotations.SerializedName

data class Walker(
    val id: Int,
    val name: String,
    val email: String,

    @SerializedName("photoUrl")
    val photoUrl: String? = null,

    val rating: Double? = null,

    @SerializedName("is_available")
    val isAvailable: Boolean = false

)
