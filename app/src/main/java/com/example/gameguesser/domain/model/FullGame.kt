package com.example.gameguesser.domain.model

data class FullGame(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val year: Int,
    val metacritic: Int,
    val platforms: List<String>,
    val genres: List<String>,
    val themes: List<String>,
    val gameModes: List<String>,
    val developers: List<String>,
    val sagaName: String
)