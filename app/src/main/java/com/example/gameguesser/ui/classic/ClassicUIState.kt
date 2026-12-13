package com.example.gameguesser.ui.classic

import com.example.gameguesser.domain.model.FullGame
import com.example.gameguesser.domain.model.GameSummary
import com.example.gameguesser.domain.model.GuessComparison
import com.example.gameguesser.ui.blur.GameStatus

data class ClassicUiState(
    val status: GameStatus = GameStatus.LOADING,
    val secretGame: FullGame? = null,
    val livesLeft: Int = 10,
    val maxLives: Int = 10,
    val wrongAttempts: Int = 0,
    val guesses: List<GuessComparison> = emptyList(),
    val unlockedHints: List<String> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<GameSummary> = emptyList(),
    val isSearching: Boolean = false,
    val isEvaluatingGuess: Boolean = false,
    val totalWins: Int = 0,
    val errorMessage: String? = null
)