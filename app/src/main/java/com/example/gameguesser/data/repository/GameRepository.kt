package com.example.gameguesser.data.repository

import com.example.gameguesser.data.remote.GameDto
import com.example.gameguesser.data.remote.RawgApiService
import com.example.gameguesser.data.remote.RetrofitInstance
import com.example.gameguesser.domain.model.FullGame
import com.example.gameguesser.domain.model.GameSummary

// Comunica con l'API tramite le chiamate definite nel Service e traduce i DTO in modelli del dominio
class GameRepository(private val api: RawgApiService = RetrofitInstance.api) {
    //Tag che identificano le modalità di gioco
    private val modeKeywords = setOf(
        "singleplayer", "multiplayer", "co-op", "online co-op",
        "local co-op", "split screen", "mmo", "mmorpg", "pvp", "pve",
        "cross-platform multiplayer", "party", "local multiplayer"
    )

    //Tag che identificano i temi del gioco
    private val themeKeywords = setOf(
        "fantasy", "dark fantasy", "sci-fi", "science fiction", "cyberpunk",
        "horror", "survival horror", "psychological horror",
        "survival", "stealth", "war", "world war ii", "world war i", "military",
        "historical", "medieval", "western", "pirates", "vikings", "mythology",
        "comedy", "funny", "parody", "satire",
        "post-apocalyptic", "zombies", "vampire", "space", "aliens",
        "crime", "detective", "mystery", "noir", "superhero", "anime",
        "open world", "sandbox", "roguelike", "roguelite", "souls-like",
        "hack and slash", "turn-based", "tactical", "battle royale", "music", "rhythm"
    )


    private fun GameDto.toSummary() = GameSummary(
        id = id,
        name = name,
        releaseYear = released?.take(4) ?: "?",
        imageUrl = background_image ?: "",
        metacritic = metacritic ?: 0
    )

    private fun GameDto.toFullGame(sagaName: String): FullGame {
        val tags = tags?.filter { it.language == "eng" }?.map { it.name } ?: emptyList()

        //Estrae le modalità di gioco
        val gameModes = tags.filter{ it.lowercase() in modeKeywords }

        //Estrae i temi del gioco scelto
        val themes = tags.filter { it.lowercase() in themeKeywords }

        return FullGame(
            id = id,
            name = name,
            imageUrl = background_image,
            year = released?.take(4)?.toIntOrNull() ?: 0,
            metacritic = metacritic ?: 0,
            platforms = parent_platforms?.map { it.platform.name } ?: emptyList(),
            genres = genres?.map { it.name } ?: emptyList(), //Es: Action, RPG, Shooter, Simulation
            themes = themes.ifEmpty { listOf("Nessun genere") },    //Es: Fantasy, Horror, Stealth, War
            gameModes = gameModes.ifEmpty { listOf("Singleplayer") },
            developers = developers?.map { it.name } ?: emptyList(),
            sagaName = sagaName
        )
    }

    //seleziona da un lista filtrata un gioco casuale insieme all'immagine
    suspend fun getRandomGameWithImage(): Result<GameSummary> = runCatching {
        val randomPage = (1..6).random()
        val response = api.getPopularGames(metacritic = "50,100", pageSize = 30, page = randomPage)
        response.results.filter { !it.background_image.isNullOrBlank() }
            .randomOrNull()
            ?.toSummary()
            ?: throw IllegalStateException("Nessuna immagine trovata")
    }

    //funzione simile alla precedente ma qui se prende il gioco completo
    suspend fun getRandomSecretFullGame(): Result<FullGame> = runCatching {
        val randomPage = (1..5).random()
        val popular = api.getPopularGames(metacritic = "50,100", pageSize = 20, page = randomPage)
        val chosen = popular.results.randomOrNull() ?: throw IllegalStateException("Nessun gioco trovato")
        getFullGameDetails(chosen.id).getOrThrow()
    }

    //dato un id un gioco restituisce i dettagli
    suspend fun getFullGameDetails(gameId: Int): Result<FullGame> = runCatching {
        val details = api.getGameDetails(gameId)
        val series = runCatching { api.getGameSeries(gameId).results }.getOrDefault(emptyList())

        val sagaName = if (series.isNotEmpty()) {
            val allInSeries = series + details
            allInSeries.minByOrNull { it.released ?: "9999" }?.name ?: "Nessuna"
        } else {
            "Nessuna"
        }

        details.toFullGame(sagaName)
    }

    suspend fun searchGames(query: String): Result<List<GameSummary>> = runCatching {
        api.searchGames(query = query.trim()).results.map { it.toSummary() }
    }
    suspend fun getHigherLowerPool(): Result<List<GameSummary>> = runCatching {
        val randomPage = (1..10).random()
        val response = api.getPopularGames(
            metacritic = "20,100",
            pageSize = 40,
            page = randomPage
        )
        val valid = response.results
            .filter { !it.background_image.isNullOrBlank() && (it.metacritic ?: 0) > 0 && !it.released.isNullOrBlank() }
            .map { it.toSummary() }
            .shuffled()

        if (valid.size < 2) throw IllegalStateException("Giochi insufficienti per avviare la sfida")
        valid
    }
}