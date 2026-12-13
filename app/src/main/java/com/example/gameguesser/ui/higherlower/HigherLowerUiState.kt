package com.example.gameguesser.ui.higherlower

import com.example.gameguesser.domain.model.GameMode
import com.example.gameguesser.domain.model.GameSummary
import com.example.gameguesser.ui.blur.GameStatus

data class HigherLowerUiState(
    val mode: GameMode = GameMode.HIGHER_LOWER_META,
    val status: GameStatus = GameStatus.LOADING,
    val upGame: GameSummary? = null,   // Gioco noto (in alto)
    val downGame: GameSummary? = null,  // Gioco da indovinare (in basso)
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val revealRightValue: Boolean = false,
    val errorMessage: String? = null
)