package com.example.firstapp.data

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Info(
    val count: Int,
    val totalPages: Int,
    val nextPage: String?,
    val previousPage: String?
)