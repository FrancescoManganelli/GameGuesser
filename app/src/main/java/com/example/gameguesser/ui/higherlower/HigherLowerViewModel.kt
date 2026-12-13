package com.example.gameguesser.ui.higherlower

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gameguesser.data.local.StatsManager
import com.example.gameguesser.data.repository.GameRepository
import com.example.gameguesser.domain.model.GameMode
import com.example.gameguesser.domain.model.GameSummary
import com.example.gameguesser.ui.blur.GameStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//si setta la logica della modalità
class HigherLowerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository()
    private val statsManager = StatsManager(application)

    private val _uiState = MutableStateFlow(HigherLowerUiState())
    val uiState: StateFlow<HigherLowerUiState> = _uiState.asStateFlow()

    private val gamePool = ArrayDeque<GameSummary>()
    private val seenIds = mutableSetOf<Int>()

    //controllo per verificare quale delle 2 modalità si è scelto
    fun initMode(mode: GameMode) {
        val best = if (mode == GameMode.HIGHER_LOWER_META) {
            statsManager.getBestMetaStreak()
        } else {
            statsManager.getBestYearStreak()
        }
        _uiState.update { it.copy(mode = mode, bestStreak = best) }
        startNewGame()
    }

    //si impostano i valori di default
    fun startNewGame() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = GameStatus.LOADING,
                    upGame = null,
                    downGame = null,
                    currentStreak = 0,
                    revealRightValue = false,
                    errorMessage = null
                )
            }
            gamePool.clear()
            seenIds.clear()

            refillPoolIfNeeded().onSuccess {
                val first = drawNextGame()
                val second = drawNextGame()
                if (first != null && second != null) {
                    _uiState.update {
                        it.copy(status = GameStatus.PLAYING, upGame = first, downGame = second)
                    }
                } else {
                    _uiState.update {
                        it.copy(status = GameStatus.ERROR, errorMessage = "Impossibile caricare i giochi")
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(status = GameStatus.ERROR, errorMessage = err.localizedMessage ?: "Errore di rete")
                }
            }
        }
    }

    //una volta che si finiscono i giochi viene richiamata l'api per averne altri
    private suspend fun refillPoolIfNeeded(): Result<Unit> = runCatching {
        if (gamePool.size < 5) {
            val fresh = repository.getHigherLowerPool().getOrThrow()
            fresh.filter { it.id !in seenIds }.forEach { gamePool.addLast(it) }
        }
    }

    private fun drawNextGame(): GameSummary? {
        val next = gamePool.removeFirstOrNull() ?: return null
        seenIds.add(next.id)
        return next
    }

    //gestione dei valori in base alle scelte fatte
    fun onGuess(isHigherChosen: Boolean) {
        val current = _uiState.value
        val up = current.upGame ?: return
        val down = current.downGame ?: return
        if (current.status != GameStatus.PLAYING || current.revealRightValue) return

        val upVal = getTargetValue(up, current.mode)
        val downVal = getTargetValue(down, current.mode)

        // Pareggio conta sempre come valido per non penalizzare l'utente
        val isCorrect = if (isHigherChosen) downVal >= upVal else downVal <= upVal

        viewModelScope.launch {
            // Mostra il valore nascosto e poi passa al prossimo round
            _uiState.update { it.copy(revealRightValue = true) }
            delay(900)

            if (isCorrect) {
                val newStreak = current.currentStreak + 1
                if (current.mode == GameMode.HIGHER_LOWER_META) {
                    statsManager.updateBestMetaStreak(newStreak)
                } else {
                    statsManager.updateBestYearStreak(newStreak)
                }
                val updatedBest = maxOf(current.bestStreak, newStreak)

                refillPoolIfNeeded()
                val nextChallenger = drawNextGame()

                if (nextChallenger != null) {
                    _uiState.update {
                        it.copy(
                            upGame = down,
                            downGame = nextChallenger,
                            currentStreak = newStreak,
                            bestStreak = updatedBest,
                            revealRightValue = false
                        )
                    }
                } else {
                    _uiState.update { it.copy(status = GameStatus.WON, currentStreak = newStreak, bestStreak = updatedBest) }
                }
            } else {
                _uiState.update { it.copy(status = GameStatus.LOST) }
            }
        }
    }

    private fun getTargetValue(game: GameSummary, mode: GameMode): Int {
        return if (mode == GameMode.HIGHER_LOWER_META) {
            game.metacritic
        } else {
            game.releaseYear.toIntOrNull() ?: 0
        }
    }
}