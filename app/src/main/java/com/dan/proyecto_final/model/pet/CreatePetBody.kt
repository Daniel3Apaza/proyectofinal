package com.dan.proyecto_final.model.pet

import com.google.gson.annotations.SerializedName

data class CreatePetBody(
    val name: String,

    @SerializedName(value = "type", alternate = ["species"])
    val type: String,

    @SerializedName(value = "notes", alternate = ["notas"])
    val notes: String?
)
