package com.example.gameguesser.data.local

// importo il contesto per salvare i dati condivisi
import android.content.Context

// salva i dati globali del gioco, in questo caso le vittorie
class StatsManager(context: Context) {
    private val prefs = context.getSharedPreferences("gameguesser_stats", Context.MODE_PRIVATE)

    fun getBlurWins(): Int = prefs.getInt("blur_wins", 0)
    fun incrementBlurWins() {
        prefs.edit().putInt("blur_wins", getBlurWins() + 1).apply()
    }

    fun getClassicWins(): Int = prefs.getInt("classic_wins", 0)
    fun incrementClassicWins() {
        prefs.edit().putInt("classic_wins", getClassicWins() + 1).apply()
    }

    fun getBestYearStreak(): Int = prefs.getInt("best_year_streak", 0)
    fun updateBestYearStreak(streak: Int) {
        if (streak > getBestYearStreak()) {
            prefs.edit().putInt("best_year_streak", streak).apply()
        }
    }

    fun getBestMetaStreak(): Int = prefs.getInt("best_meta_streak", 0)
    fun updateBestMetaStreak(streak: Int) {
        if (streak > getBestMetaStreak()) {
            prefs.edit().putInt("best_meta_streak", streak).apply()
        }
    }
}