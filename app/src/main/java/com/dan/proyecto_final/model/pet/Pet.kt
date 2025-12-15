package com.dan.proyecto_final.model.pet

import com.google.gson.annotations.SerializedName

data class Pet(
    val id: Int,

    @SerializedName(value = "name", alternate = ["nombre"])
    val name: String,

    // ✅ soporta backend que devuelva: type / species / petType / tipo
    @SerializedName(value = "type", alternate = ["species", "petType", "tipo"])
    val type: String?,

    // ✅ por si viene como photo_url / photo
    @SerializedName(value = "photoUrl", alternate = ["photo_url", "photo"])
    val photoUrl: String?,

    // ✅ por si viene como notas / note
    @SerializedName(value = "notes", alternate = ["notas", "nota", "note", "description", "descripcion"])
    val notes: String?,

    // ✅ por si viene owner_id
    @SerializedName(value = "ownerId", alternate = ["owner_id", "idOwner", "id_dueno"])
    val ownerId: Int
)
