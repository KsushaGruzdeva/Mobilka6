package com.example.firstapp.network

import android.util.Log
import com.example.firstapp.data.DisneyCharacter
import com.example.firstapp.data.DisneyResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiServiceImpl: ApiService {
    private val client = HttpClient{
        install(ContentNegotiation){
            json(Json{
                ignoreUnknownKeys = true
            })
        }

        install(HttpTimeout){
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }

        install(Logging){
            level = LogLevel.ALL
            logger = Logger.DEFAULT
        }
    }

    override suspend fun getCharacters(page: Int): List<DisneyCharacter> {
        Log.d("TAG",  "ApiService code")
        return try {
            val response = client
                .get("https://api.disneyapi.dev/character?page=$page")

            Log.d("TAG",  "${response.status.value} code")
            val responseString = response.body<String>()
            Log.d("TAG", "Raw response: $responseString")

            val disneyResponse = response.body<DisneyResponse>()
            Log.d("TAG", "${disneyResponse.data.size} items")
            disneyResponse.data
        } catch (e: Exception) {
            Log.d("TAG",  "${e.message} error")
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getCharactersPage(page: Int): List<DisneyCharacter> {
        return getCharacters(page)
    }
}