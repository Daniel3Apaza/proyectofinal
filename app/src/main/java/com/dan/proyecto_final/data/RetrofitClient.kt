package com.dan.proyecto_final.data

import android.content.Context
import com.dan.proyecto_final.util.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://apimascotas.jmacboy.com/api/"

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val authInterceptor = Interceptor { chain ->
        val req = chain.request()

        val ctx = appContext
        val token = if (ctx != null) SessionManager(ctx).getToken() else null

        val newReq = if (!token.isNullOrBlank()) {
            req.newBuilder()
                .header("Authorization", "Bearer $token")                .build()
        } else req

        chain.proceed(newReq)
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ApiService = retrofit.create(ApiService::class.java)
}
