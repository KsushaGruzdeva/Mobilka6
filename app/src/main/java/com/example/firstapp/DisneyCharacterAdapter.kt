package com.example.firstapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.firstapp.data.DisneyCharacter

class DisneyCharacterAdapter : RecyclerView.Adapter<DisneyCharacterAdapter.CharacterViewHolder>() {

    private var characters: List<DisneyCharacter> = emptyList()

    inner class CharacterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivCharacter: ImageView = itemView.findViewById(R.id.ivCharacter)
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvFilms: TextView = itemView.findViewById(R.id.tvFilms)
        private val tvTvShows: TextView = itemView.findViewById(R.id.tvTvShows)

        fun bind(character: DisneyCharacter) {
            tvName.text = character.name.ifEmpty { "Unknown Character" }

            // Загрузка изображения с Coil
            character.imageUrl?.let { imageUrl ->
                ivCharacter.load(imageUrl) {
                    placeholder(R.drawable.ic_person)
                    error(R.drawable.ic_person)
                    crossfade(true)
                }
            } ?: run {
                ivCharacter.setImageResource(R.drawable.ic_person)
            }

            // Фильмы
            tvFilms.text = if (character.films.isNotEmpty()) {
                "Films: ${character.films.take(2).joinToString(", ")}"
            } else {
                "No films"
            }

            // TV шоу
            tvTvShows.text = if (character.tvShows.isNotEmpty()) {
                "TV: ${character.tvShows.take(2).joinToString(", ")}"
            } else {
                "No TV shows"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_disney_character, parent, false)
        return CharacterViewHolder(view)
    }

    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        holder.bind(characters[position])
    }

    override fun getItemCount(): Int = characters.size

    fun submitList(newCharacters: List<DisneyCharacter>) {
        characters = newCharacters
    }
}