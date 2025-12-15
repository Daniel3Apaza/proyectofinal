package com.dan.proyecto_final.vm

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dan.proyecto_final.data.ApiService
import com.dan.proyecto_final.data.RetrofitClient
import com.dan.proyecto_final.model.auth.CurrentUser
import com.dan.proyecto_final.model.user.FileUtils
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException

class WalkerProfileViewModel(
    private val api: ApiService = RetrofitClient.api
) : ViewModel() {

    var currentWalker by mutableStateOf<CurrentUser?>(null)
        private set

    var photoUri by mutableStateOf<Uri?>(null)
        private set

    fun loadWalker() {
        viewModelScope.launch {
            try {
                val r = api.getCurrentUser()
                if (r.isSuccessful) currentWalker = r.body()
            } catch (_: Exception) {}
        }
    }

    fun updatePhotoUri(uri: Uri?) {
        photoUri = uri
    }

    fun uploadPhoto(
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uri = photoUri ?: run {
            onError("Primero selecciona una foto")
            return
        }

        viewModelScope.launch {
            try {
                val file = FileUtils.getFileFromUri(context, uri)
                val requestBody = file.asRequestBody("image/*".toMediaType())

                val part = MultipartBody.Part.createFormData(
                    name = "photo",
                    filename = file.name,
                    body = requestBody
                )

                val response = api.uploadWalkerPhoto(part)
                if (response.isSuccessful) {
                    currentWalker = response.body()
                    photoUri = null
                    onSuccess()
                } else {
                    onError("HTTP ${response.code()}: ${response.errorBody()?.string() ?: response.message()}")
                }

            } catch (e: HttpException) {
                onError("Error HTTP al subir foto (código ${e.code()})")
            } catch (e: Exception) {
                onError(e.message ?: "Error al subir foto")
            }
        }
    }
}
