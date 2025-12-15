package com.dan.proyecto_final.screen.walker.walks

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.dan.proyecto_final.data.WalkerRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@Composable
fun WalkerTrackingController(
    isActive: Boolean,
    repo: WalkerRepository,
    intervalMs: Long = 15_000L,
    onError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val fused = LocationServices.getFusedLocationProviderClient(context)

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect

        while (currentCoroutineContext().isActive) {
            try {
                if (!hasLocationPermission(context)) {
                    onError("Permiso de ubicación no concedido.")
                    return@LaunchedEffect
                }

                var loc = getLastLocationSafe(fused)

                if (loc == null) {
                    loc = getCurrentLocationSafe(fused)
                }

                if (loc == null) {
                    onError("No se pudo obtener ubicación (GPS).")
                } else {
                    repo.sendLocation(loc.latitude, loc.longitude)
                }
            } catch (se: SecurityException) {
                onError("Permiso de ubicación no válido.")
                return@LaunchedEffect
            } catch (e: Exception) {
                onError(e.message ?: "Error enviando ubicación")
            }

            delay(intervalMs)
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
private suspend fun getLastLocationSafe(
    fused: com.google.android.gms.location.FusedLocationProviderClient
): Location? = suspendCancellableCoroutine { cont ->
    fused.lastLocation
        .addOnSuccessListener { cont.resume(it) }
        .addOnFailureListener { cont.resume(null) }
}

@SuppressLint("MissingPermission")
private suspend fun getCurrentLocationSafe(
    fused: com.google.android.gms.location.FusedLocationProviderClient
): Location? = suspendCancellableCoroutine { cont ->
    fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { cont.resume(it) }
        .addOnFailureListener { cont.resume(null) }
}
