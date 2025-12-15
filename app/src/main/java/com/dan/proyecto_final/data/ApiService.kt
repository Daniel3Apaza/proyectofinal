package com.dan.proyecto_final.data

import com.dan.proyecto_final.model.auth.AuthResponse
import com.dan.proyecto_final.model.auth.ClientRegisterRequest
import com.dan.proyecto_final.model.auth.CurrentUser
import com.dan.proyecto_final.model.auth.LoginRequest
import com.dan.proyecto_final.model.auth.WalkerRegisterRequest
import com.dan.proyecto_final.model.pet.CreatePetBody
import com.dan.proyecto_final.model.pet.Pet
import com.dan.proyecto_final.model.review.Review
import com.dan.proyecto_final.model.review.ReviewBody
import com.dan.proyecto_final.model.user.NearbyBody
import com.dan.proyecto_final.model.user.Walker
import com.dan.proyecto_final.model.user.WalkerLocationBody
import com.dan.proyecto_final.model.walk.AvailabilityBody
import com.dan.proyecto_final.model.walk.CreateWalkBody
import com.dan.proyecto_final.model.walk.Walk
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ---------- AUTH ----------
    @POST("auth/clientlogin")
    suspend fun clientLogin(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/walkerlogin")
    suspend fun walkerLogin(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/clientregister")
    suspend fun clientRegister(@Body body: ClientRegisterRequest): Response<Unit>

    @POST("auth/walkerregister")
    suspend fun walkerRegister(@Body body: WalkerRegisterRequest): Response<Unit>

    // ---------- ME ----------
    @GET("me")
    suspend fun getCurrentUser(): Response<CurrentUser>

    // ---------- PETS ----------
    @GET("pets")
    suspend fun getPets(): Response<List<Pet>>

    @POST("pets")
    suspend fun createPet(@Body body: CreatePetBody): Response<Pet>

    @PUT("pets/{id}")
    suspend fun updatePet(@Path("id") id: Int, @Body body: CreatePetBody): Response<Pet>

    @DELETE("pets/{id}")
    suspend fun deletePet(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("pets/{id}/photo")
    suspend fun uploadPetPhoto(@Path("id") id: Int, @Part photo: MultipartBody.Part): Response<Pet>

    // ---------- WALKS (CLIENTE) ----------
    @GET("walks")
    suspend fun getWalks(): Response<List<Walk>>

    // OJO: backend puede devolver vacío => Unit para evitar Gson error
    @POST("walks")
    suspend fun createWalk(@Body body: CreateWalkBody): Response<Unit>

    @GET("walks/{id}")
    suspend fun getWalkById(@Path("id") id: Int): Response<Walk>

    @POST("walks/{id}/review")
    suspend fun sendReview(@Path("id") walkId: Int, @Body body: ReviewBody): Response<Review>

    // ---------- WALKERS ----------
    @POST("walkers/nearby")
    suspend fun walkersNearby(@Body body: NearbyBody): Response<List<Walker>>

    @POST("walkers/availability")
    suspend fun setWalkerAvailability(@Body body: AvailabilityBody): Response<Unit>

    @POST("walkers/location")
    suspend fun sendWalkerLocation(@Body body: WalkerLocationBody): Response<Unit>

    @Multipart
    @POST("walkers/photo")
    suspend fun uploadWalkerPhoto(@Part photo: MultipartBody.Part): Response<CurrentUser>

    @Multipart
    @POST("owners/photo")
    suspend fun uploadOwnerPhoto(@Part photo: MultipartBody.Part): Response<CurrentUser>

    // ---------- WALKER WALKS ----------
    @GET("walks/pending")
    suspend fun getWalkerPendingWalks(): Response<List<Walk>>

    @GET("walks/accepted")
    suspend fun getWalkerAcceptedWalks(): Response<List<Walk>>

    @POST("walks/{id}/accept")
    suspend fun acceptWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/reject")
    suspend fun rejectWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/start")
    suspend fun startWalk(@Path("id") id: Int): Response<Unit>

    @POST("walks/{id}/end")
    suspend fun endWalk(@Path("id") id: Int): Response<Unit>
}
