package com.example.gameguesser.domain.model

data class GameSummary(
    val id: Int,
    val name: String,
    val releaseYear: String,
    val imageUrl: String,
    val metacritic: Int = 0
)