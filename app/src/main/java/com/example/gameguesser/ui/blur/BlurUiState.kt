package com.example.gameguesser.ui.blur

import com.example.gameguesser.domain.model.GameSummary

//classi che gesticono lo stato della schermata
enum class GameStatus {
    LOADING, PLAYING, WON, LOST, ERROR
}

data class BlurUiState(
    val status: GameStatus = GameStatus.LOADING,
    val secretGame: GameSummary? = null,
    val livesLeft: Int = 5,
    val maxLives: Int = 5,
    val blurRadiusDp: Float = 25f, // Parte molto sfocato (25.dp) e scende a ogni errore
    val searchQuery: String = "",
    val searchResults: List<GameSummary> = emptyList(),
    val wrongGuesses: List<String> = emptyList(),
    val isSearching: Boolean = false,
    val totalWins: Int = 0,
    val errorMessage: String? = null
)