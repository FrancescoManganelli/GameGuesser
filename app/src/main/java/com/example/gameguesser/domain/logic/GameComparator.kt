package com.example.gameguesser.domain.logic

import com.example.gameguesser.domain.model.FullGame
import com.example.gameguesser.domain.model.GuessComparison
import com.example.gameguesser.domain.model.MatchStatus
import kotlin.math.abs

//si crea un oggetto per poter comparare il gioco scelto da noi con quello dal codice
object GameComparator {

    //questa funzione verifica se le varie stringhe coincidono del tutto, solo parzialmente oppure nessuna
    private fun compareLists(guess: List<String>, target: List<String>): MatchStatus {
        val gSet = guess.map { it.lowercase() }.toSet()
        val tSet = target.map { it.lowercase() }.toSet()
        return when {
            gSet == tSet && gSet.isNotEmpty() -> MatchStatus.EXACT
            gSet.intersect(tSet).isNotEmpty() -> MatchStatus.PARTIAL
            else -> MatchStatus.WRONG
        }
    }

    //funzione che permette di comparare i numeri restituendo la freccia in su se è più alto o in giù se è più basso
    private fun compareNumbers(guess: Int, target: Int, yellowThreshold: Int): Pair<MatchStatus, String> {
        if (guess == 0 || target == 0) return Pair(MatchStatus.WRONG, if (guess == 0) "N/D" else "$guess")
        val diff = target - guess
        val arrow = when {
            diff > 0 -> " ⬆️"
            diff < 0 -> " ⬇️"
            else -> ""
        }
        val status = when {
            diff == 0 -> MatchStatus.EXACT
            abs(diff) <= yellowThreshold -> MatchStatus.PARTIAL
            else -> MatchStatus.WRONG
        }
        return Pair(status, "$guess$arrow")
    }

    //questa funzione è la funzione che fa tutti i confronti tra il nostro gioco e quello da indovinare
    fun evaluateGuess(guess: FullGame, secret: FullGame): GuessComparison {
        val (yearStatus, yearText) = compareNumbers(guess.year, secret.year, yellowThreshold = 2)
        val (metaStatus, metaText) = compareNumbers(guess.metacritic, secret.metacritic, yellowThreshold = 5)

        val isSameSaga = (guess.sagaName != "Nessuna" && guess.sagaName.equals(secret.sagaName, ignoreCase = true)) ||
                (guess.sagaName == "Nessuna" && secret.sagaName == "Nessuna")

        return GuessComparison(
            guessedGameName = guess.name,
            platformsStatus = compareLists(guess.platforms, secret.platforms),
            platformsText = guess.platforms.ifEmpty { listOf("N/D") }.joinToString(", "),
            genresStatus = compareLists(guess.genres, secret.genres),
            genresText = guess.genres.ifEmpty { listOf("N/D") }.joinToString(", "),
            themesStatus = compareLists(guess.themes, secret.themes),
            themesText = guess.themes.ifEmpty { listOf("N/D") }.joinToString(", "),
            gameModesStatus = compareLists(guess.gameModes, secret.gameModes),
            gameModesText = guess.gameModes.ifEmpty { listOf("N/D") }.joinToString(", "),
            yearStatus = yearStatus,
            yearText = yearText,
            developersStatus = compareLists(guess.developers, secret.developers),
            developersText = guess.developers.ifEmpty { listOf("N/D") }.joinToString(", "),
            sagaStatus = if (isSameSaga) MatchStatus.EXACT else MatchStatus.WRONG,
            sagaText = guess.sagaName,
            metacriticStatus = metaStatus,
            metacriticText = metaText
        )
    }
}