package com.example.firstapp

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.data.DisneyCharacter
import kotlinx.coroutines.launch

class CharacterViewModel : ViewModel() {

    val characters = MutableLiveData<List<DisneyCharacter>>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String?>()

    private val repository = CharacterRepository()

    fun loadCharacters() {
        isLoading.value = true
        error.value = ""

        Log.d("TAG", "characterViewModel start load character")

        viewModelScope.launch {
            try {
                val result = repository.getCharacters()
                Log.d("TAG", "characterViewModel getCharacter ${result.size}")
                characters.value = result

                if (result.isEmpty()) {
                    error.value = "Не удалось загрузить персонажей"
                }
            } catch (e: Exception) {
                error.value = "Ошибка: ${e.message}"
                characters.value = emptyList()
            } finally {
                isLoading.value = false
            }
        }
    }
}