package com.dan.proyecto_final.model.review

data class Review(
    val id: Int,
    val walkId: Int,
    val rating: Int,
    val comment: String?,
    val createAt: String,
    val reviewerName: String? = null

)