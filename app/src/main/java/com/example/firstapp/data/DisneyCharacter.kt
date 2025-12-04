package com.example.firstapp.data

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class DisneyCharacter(
    val _id: Int,
    val name: String,
    val imageUrl: String? = null,
    val films: List<String> = emptyList(),
    val shortFilms: List<String> = emptyList(),
    val tvShows: List<String> = emptyList(),
    val videoGames: List<String> = emptyList(),
    val parkAttractions: List<String> = emptyList(),
    val allies: List<String> = emptyList(),
    val enemies: List<String> = emptyList()
)