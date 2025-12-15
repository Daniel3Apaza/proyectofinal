package com.dan.proyecto_final.model.walk

import com.google.gson.annotations.SerializedName

data class AvailabilityBody(
    @SerializedName("is_available")
    val isAvailable: Boolean
)
