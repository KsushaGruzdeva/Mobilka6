package com.example.firstapp.data

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DisneyResponse(
    val info: Info,
    val data: List<DisneyCharacter>
)
