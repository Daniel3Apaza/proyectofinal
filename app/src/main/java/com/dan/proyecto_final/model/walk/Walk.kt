package com.dan.proyecto_final.model.walk

import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.model.user.Walker
import com.google.gson.annotations.SerializedName

data class Walk(
    val id: Int,

    @SerializedName("pet")
    val pet: Pet? = null,

    @SerializedName("walker_id")
    val walkerId: Int? = null,

    @SerializedName("owner_id")
    val ownerId: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("scheduled_at")
    val scheduledAt: String? = null,

    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,

    @SerializedName("notes")
    val notes: String? = null,

    @SerializedName("walker")
    val walker: Walker? = null,

    @SerializedName("photos")
    val photos: List<String> = emptyList(),

    @SerializedName("route")
    val route: List<WalkLocationPoint> = emptyList()
) {
    val date: String?
        get() = scheduledAt?.take(10) // "YYYY-MM-DD"

    val hour: String?
        get() = scheduledAt?.substring(11, 16) // "HH:mm"
}
