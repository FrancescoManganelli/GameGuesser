package com.example.gameguesser.domain.model

enum class GameMode(val title: String, val subtitle: String) {
    CLASSIC_SPECS(
        title = "Modalità Classica",
        subtitle = "10 vite • Piattaforme, Genere, Temi, Anno, Modalità, Studio, Saga, Voto"
    ),
    BLUR_IMAGE(
        title = "Copertina Sfocata",
        subtitle = "L'immagine diventa più nitida a ogni tentativo errato"
    ),
    HIGHER_LOWER_YEAR(
        title = "Higher or Lower: Anno",
        subtitle = "Quale gioco è uscito più recentemente?",
    ),
    HIGHER_LOWER_META(
        title = "Higher or Lower: Metacritic",
        subtitle = "Quale gioco ha il voto della critica più alto?",
    )
}