package com.example.gameguesser.domain.model

enum class MatchStatus {
    EXACT, PARTIAL, WRONG
}

data class GuessComparison(
    val guessedGameName: String,
    val platformsStatus: MatchStatus,
    val platformsText: String,
    val genresStatus: MatchStatus,
    val genresText: String,
    val themesStatus: MatchStatus,
    val themesText: String,
    val gameModesStatus: MatchStatus,
    val gameModesText: String,
    val yearStatus: MatchStatus,
    val yearText: String,
    val developersStatus: MatchStatus,
    val developersText: String,
    val sagaStatus: MatchStatus,
    val sagaText: String,
    val metacriticStatus: MatchStatus,
    val metacriticText: String
)