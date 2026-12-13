package com.example.gameguesser.ui.classic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gameguesser.data.local.StatsManager
import com.example.gameguesser.data.repository.GameRepository
import com.example.gameguesser.domain.logic.GameComparator
import com.example.gameguesser.domain.model.GameSummary
import com.example.gameguesser.ui.blur.GameStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//gestione della logica della schermata
class ClassicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository()
    private val statsManager = StatsManager(application)

    private val _uiState = MutableStateFlow(ClassicUiState(totalWins = statsManager.getClassicWins()))
    val uiState: StateFlow<ClassicUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        startNewGame()
    }

    //si settano i valori di default
    fun startNewGame() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = GameStatus.LOADING,
                    secretGame = null,
                    livesLeft = 10,
                    wrongAttempts = 0,
                    guesses = emptyList(),
                    unlockedHints = emptyList(),
                    searchQuery = "",
                    searchResults = emptyList(),
                    errorMessage = null
                )
            }

            repository.getRandomSecretFullGame()
                .onSuccess { game ->
                    _uiState.update { it.copy(status = GameStatus.PLAYING, secretGame = game) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(status = GameStatus.ERROR, errorMessage = error.localizedMessage ?: "Errore di connessione")
                    }
                }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()

        if (newQuery.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(400)
            _uiState.update { it.copy(isSearching = true) }
            repository.searchGames(newQuery)
                .onSuccess { results ->
                    val triedNames = _uiState.value.guesses.map { it.guessedGameName.lowercase() }.toSet()
                    val filtered = results.filter { it.name.lowercase() !in triedNames }
                    _uiState.update { it.copy(searchResults = filtered, isSearching = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
                }
        }
    }

    fun onGameSelected(selectedSummary: GameSummary) {
        val current = _uiState.value
        val target = current.secretGame ?: return
        if (current.status != GameStatus.PLAYING || current.isEvaluatingGuess) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(searchQuery = "", searchResults = emptyList(), isEvaluatingGuess = true)
            }

            repository.getFullGameDetails(selectedSummary.id)
                .onSuccess { guessedFull ->
                    val comparison = GameComparator.evaluateGuess(guessedFull, target)
                    val updatedGuesses = listOf(comparison) + _uiState.value.guesses

                    if (guessedFull.id == target.id) {
                        statsManager.incrementClassicWins()
                        _uiState.update {
                            it.copy(
                                status = GameStatus.WON,
                                guesses = updatedGuesses,
                                isEvaluatingGuess = false,
                                totalWins = statsManager.getClassicWins()
                            )
                        }
                    } else {
                        val remainingLives = _uiState.value.livesLeft - 1
                        _uiState.update {
                            it.copy(
                                status = if (remainingLives <= 0) GameStatus.LOST else GameStatus.PLAYING,
                                livesLeft = remainingLives,
                                wrongAttempts = it.wrongAttempts + 1,
                                guesses = updatedGuesses,
                                isEvaluatingGuess = false
                            )
                        }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isEvaluatingGuess = false) }
                }
        }
    }

    fun unlockRandomHint() {
        val current = _uiState.value
        val target = current.secretGame ?: return
        if (current.status != GameStatus.PLAYING || current.wrongAttempts < 4 || current.livesLeft <= 1) return

        val availableHints = buildList {
            if (target.developers.isNotEmpty()) add("Sviluppatore: ${target.developers.joinToString()}")
            if (target.year > 0) add("Anno di uscita: ${target.year}")
            if (target.genres.isNotEmpty()) add("Genere: ${target.genres.first()}")
            if (target.gameModes.isNotEmpty()) add("Modalità: ${target.gameModes.first()}")
            if (target.themes.isNotEmpty()) add("Tema: ${target.themes.first()}")
            if (target.sagaName != "Nessuna") add("Saga: ${target.sagaName}")
            if (target.platforms.isNotEmpty()) add("Piattaforma: ${target.platforms.first()}")
        }.filter { it !in current.unlockedHints }

        if (availableHints.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    livesLeft = it.livesLeft - 1,
                    unlockedHints = it.unlockedHints + availableHints.random()
                )
            }
        }
    }
}