package com.dan.proyecto_final.data

import com.dan.proyecto_final.model.pet.CreatePetBody
import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.model.user.NearbyBody
import com.dan.proyecto_final.model.user.Walker
import com.dan.proyecto_final.model.walk.CreateWalkBody
import com.dan.proyecto_final.model.walk.Walk
import okhttp3.MultipartBody

class ClientRepository {
    private val api = RetrofitClient.api

    suspend fun getPets(): List<Pet> {
        val r = api.getPets()
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()?.take(300)}")
        return r.body() ?: emptyList()
    }

    suspend fun createPet(body: CreatePetBody): Pet {
        val r = api.createPet(body)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()?.take(300)}")
        return r.body() ?: throw Exception("Pet vacío")
    }

    suspend fun updatePet(id: Int, body: CreatePetBody): Pet {
        val r = api.updatePet(id, body)
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()?.take(300)}")
        return r.body() ?: throw Exception("Pet vacío")
    }

    suspend fun deletePet(id: Int) {
        val r = api.deletePet(id)
        if (!r.isSuccessful) {
            val err = r.errorBody()?.string()?.take(800) ?: r.message()
            throw Exception("HTTP ${r.code()}: $err")
        }
    }

    suspend fun uploadPetPhoto(petId: Int, photo: MultipartBody.Part) {
        val r = api.uploadPetPhoto(petId, photo)
        if (!r.isSuccessful) {
            val err = r.errorBody()?.string()?.take(800) ?: r.message()
            throw Exception("HTTP ${r.code()}: $err")
        }
    }

    suspend fun getWalks(): List<Walk> {
        val r = api.getWalks()
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()?.take(300)}")
        return r.body() ?: emptyList()
    }

    suspend fun createWalk(body: CreateWalkBody) {
        val r = api.createWalk(body)
        if (!r.isSuccessful) {
            val errFull = r.errorBody()?.string() ?: r.message()

            android.util.Log.e("CREATE_WALK", "HTTP ${r.code()} ERROR BODY (FULL):\n$errFull")

            val compact = errFull
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(600)

            android.util.Log.e("CREATE_WALK", "HTTP ${r.code()} ERROR (COMPACT):\n$compact")

            throw Exception("HTTP ${r.code()}: ${compact.take(200)}")
        }
    }



    suspend fun getNearbyWalkers(latitude: Double, longitude: Double): List<Walker> {
        val r = api.walkersNearby(
            NearbyBody(latitude.toString(), longitude.toString())
        )
        if (!r.isSuccessful) throw Exception("HTTP ${r.code()}: ${r.errorBody()?.string()?.take(300)}")
        return r.body() ?: emptyList()
    }

    suspend fun getWalkById(id: Int): Walk {
        val r = api.getWalkById(id)
        if (!r.isSuccessful) {
            val err = r.errorBody()?.string()?.take(800) ?: r.message()
            throw Exception("HTTP ${r.code()}: $err")
        }
        return r.body() ?: throw Exception("Respuesta vacía al obtener paseo")
    }
}
