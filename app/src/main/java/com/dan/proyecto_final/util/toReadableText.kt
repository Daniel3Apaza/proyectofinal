package com.dan.proyecto_final.util

fun String?.normalizeWalkStatus(): String = this?.trim()?.uppercase() ?: "UNKNOWN"

fun String.walkStatusLabel(): String = when (this) {
    "PENDING" -> "Pendiente"
    "ACCEPTED" -> "Aceptado"
    "REJECTED" -> "Rechazado"
    "ONGOING" -> "En curso"
    "FINISHED" -> "Finalizado"
    else -> "Desconocido"
}
