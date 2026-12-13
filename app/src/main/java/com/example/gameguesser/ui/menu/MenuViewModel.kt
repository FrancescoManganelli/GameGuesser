package com.example.gameguesser.ui.menu

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.gameguesser.data.local.StatsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(application: Application) : AndroidViewModel(application) {
    private val statsManager = StatsManager(application)

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        refreshStats()
    }

    fun refreshStats() {
        _uiState.update {
            MenuUiState(
                classicWins = statsManager.getClassicWins(),
                blurWins = statsManager.getBlurWins(),
                bestYearStreak = statsManager.getBestYearStreak(),
                bestMetaStreak = statsManager.getBestMetaStreak()
            )
        }
    }
}