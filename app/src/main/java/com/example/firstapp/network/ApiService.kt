package com.example.firstapp.network

import com.example.firstapp.data.DisneyCharacter
import com.example.firstapp.data.DisneyResponse

interface ApiService  {
    suspend fun getCharacters(page: Int = 1): List<DisneyCharacter>
    suspend fun getCharactersPage(page: Int): List<DisneyCharacter>
}