package com.dan.proyecto_final.model.walk

import com.google.gson.annotations.SerializedName

data class CreateWalkBody(
    @SerializedName("pet_id") val petId: Int,
    @SerializedName("walker_id") val walkerId: Int,
    @SerializedName("scheduled_at") val scheduledAt: String,
    @SerializedName("duration_minutes") val durationMinutes: Int,
    @SerializedName("user_address_id") val userAddressId: Int,

    val notes: String?
)
