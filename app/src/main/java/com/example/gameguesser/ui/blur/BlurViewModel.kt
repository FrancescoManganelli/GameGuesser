package com.example.gameguesser.ui.blur

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gameguesser.data.local.StatsManager
import com.example.gameguesser.data.repository.GameRepository
import com.example.gameguesser.domain.model.GameSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//gestisce la logica della modalità
class BlurViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository()
    private val statsManager = StatsManager(application)

    private val _uiState = MutableStateFlow(BlurUiState(totalWins = statsManager.getBlurWins()))
    val uiState: StateFlow<BlurUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        startNewGame()
    }

    //funzione che imposta dei valori standard quando si inizia una partita
    fun startNewGame() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = GameStatus.LOADING,
                    secretGame = null,
                    livesLeft = 5,
                    blurRadiusDp = 25f,
                    searchQuery = "",
                    searchResults = emptyList(),
                    wrongGuesses = emptyList(),
                    errorMessage = null
                )
            }

            repository.getRandomGameWithImage()
                .onSuccess { game ->
                    _uiState.update { it.copy(status = GameStatus.PLAYING, secretGame = game) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(status = GameStatus.ERROR, errorMessage = error.localizedMessage ?: "Errore di rete")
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
                    val alreadyTried = _uiState.value.wrongGuesses.map { it.lowercase() }.toSet()
                    val filtered = results.filter { it.name.lowercase() !in alreadyTried }
                    _uiState.update { it.copy(searchResults = filtered, isSearching = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
                }
        }
    }

    //funzione che gestisce la selezione del gioco
    fun onGameSelected(selectedGame: GameSummary) {
        val current = _uiState.value
        val secret = current.secretGame ?: return
        if (current.status != GameStatus.PLAYING) return

        //se il gioco è stato trovato l'immagine non sarà più sfocata
        if (selectedGame.id == secret.id) {
            statsManager.incrementBlurWins()
            _uiState.update {
                it.copy(
                    status = GameStatus.WON,
                    blurRadiusDp = 0f,
                    searchQuery = "",
                    searchResults = emptyList(),
                    totalWins = statsManager.getBlurWins()
                )
            }
        } else {
            //altrimenti scala le vite e controlla se hai perso
            val remainingLives = current.livesLeft - 1
            if (remainingLives <= 0) {
                _uiState.update {
                    it.copy(
                        status = GameStatus.LOST,
                        livesLeft = 0,
                        blurRadiusDp = 0f,
                        searchQuery = "",
                        searchResults = emptyList(),
                        wrongGuesses = listOf(selectedGame.name) + it.wrongGuesses
                    )
                }
            } else {
                val newBlur = (remainingLives * 5f)
                _uiState.update {
                    it.copy(
                        livesLeft = remainingLives,
                        blurRadiusDp = newBlur,
                        searchQuery = "",
                        searchResults = emptyList(),
                        wrongGuesses = listOf(selectedGame.name) + it.wrongGuesses
                    )
                }
            }
        }
    }
}
