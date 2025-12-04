package com.example.firstapp

import com.example.firstapp.data.DisneyCharacter
import com.example.firstapp.network.ApiServiceImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CharacterRepository {
    private val apiService = ApiServiceImpl()

    suspend fun getCharacters(): List<DisneyCharacter> {
        return withContext(Dispatchers.IO) {
            apiService.getCharacters(1)
        }
    }
}