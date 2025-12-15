package com.dan.proyecto_final.data

import android.util.Log
import com.dan.proyecto_final.model.auth.CurrentUser
import com.dan.proyecto_final.model.user.WalkerLocationBody
import com.dan.proyecto_final.model.walk.AvailabilityBody
import com.dan.proyecto_final.model.walk.Walk

class WalkerRepository {
    private val api = RetrofitClient.api

    suspend fun getMe(): CurrentUser {
        val r = api.getCurrentUser()
        val bodyErr = r.errorBody()?.string()
        Log.d("WALKER_DEBUG", "GET /me -> code=${r.code()} ok=${r.isSuccessful} err=${bodyErr?.take(200)}")

        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), bodyErr, r.message()))
        val me = r.body() ?: throw Exception("Usuario vacío")

        Log.d("WALKER_DEBUG", "ME -> id=${me.id} role=${me.role} name=${me.name}")
        return me
    }

    suspend fun activateWalker() {
        val r = api.setWalkerAvailability(AvailabilityBody(true))
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun deactivateWalker() {
        val r = api.setWalkerAvailability(AvailabilityBody(false))
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun sendLocation(latitude: Double, longitude: Double) {
        val r = api.sendWalkerLocation(
            WalkerLocationBody(
                latitude = latitude.toString(),
                longitude = longitude.toString()
            )
        )
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), r.errorBody()?.string(), r.message()))
    }

    suspend fun getPendingWalks(): List<Walk> {
        val r = api.getWalkerPendingWalks()
        val err = r.errorBody()?.string()
        Log.d("WALKER_DEBUG", "GET /walks/pending -> code=${r.code()} ok=${r.isSuccessful} err=${err?.take(200)}")

        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
        val list = r.body() ?: emptyList()

        Log.d("WALKER_DEBUG", "PENDING COUNT=${list.size}")
        if (list.isNotEmpty()) {
            val w = list.first()
            Log.d(
                "WALKER_DEBUG",
                "PENDING FIRST -> id=${w.id} status=${w.status} walkerId=${w.walkerId} walkerObjId=${w.walker?.id} ownerId=${w.ownerId}"
            )
        }
        return list
    }

    suspend fun getAcceptedWalks(): List<Walk> {
        val r = api.getWalkerAcceptedWalks()
        val err = r.errorBody()?.string()
        Log.d("WALKER_DEBUG", "GET /walks/accepted -> code=${r.code()} ok=${r.isSuccessful} err=${err?.take(200)}")

        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
        val list = r.body() ?: emptyList()

        Log.d("WALKER_DEBUG", "ACCEPTED COUNT=${list.size}")
        if (list.isNotEmpty()) {
            val w = list.first()
            Log.d(
                "WALKER_DEBUG",
                "ACCEPTED FIRST -> id=${w.id} status=${w.status} walkerId=${w.walkerId} walkerObjId=${w.walker?.id}"
            )
        }
        return list
    }

    suspend fun getWalkById(id: Int): Walk {
        val r = api.getWalkById(id)
        val err = r.errorBody()?.string()
        Log.d("WALKER_DEBUG", "GET /walks/$id -> code=${r.code()} ok=${r.isSuccessful} err=${err?.take(200)}")

        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
        return r.body() ?: throw Exception("Respuesta vacía al obtener detalle del paseo.")
    }

    suspend fun acceptWalk(id: Int) {
        val r = api.acceptWalk(id)
        val err = r.errorBody()?.string()
        Log.d("WALKER_DEBUG", "POST /walks/$id/accept -> code=${r.code()} ok=${r.isSuccessful} err=${err?.take(200)}")

        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
    }

    suspend fun rejectWalk(id: Int) {
        val r = api.rejectWalk(id)
        val err = r.errorBody()?.string()
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
    }

    suspend fun startWalk(id: Int) {
        val r = api.startWalk(id)
        val err = r.errorBody()?.string()
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
    }

    suspend fun endWalk(id: Int) {
        val r = api.endWalk(id)
        val err = r.errorBody()?.string()
        if (!r.isSuccessful) throw Exception(buildHttpError(r.code(), err, r.message()))
    }
}

fun buildHttpError(code: Int, errorBody: String?, fallbackMsg: String?): String {
    val cleanBody = errorBody?.trim()
    return if (!cleanBody.isNullOrEmpty()) {
        "HTTP $code: $cleanBody"
    } else {
        "HTTP $code: ${fallbackMsg ?: "Error"}"
    }
}
