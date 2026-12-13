package com.example.gameguesser.data.remote

import com.example.gameguesser.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
// definisce le chiamate all'API e permette di recuperari i dati richiesti
interface RawgApiService {
    //ottiene una lista di giochi in base ai filtri impostati
    @GET("games")
    suspend fun getPopularGames(
        @Query("key") apiKey: String = BuildConfig.RAWG_API_KEY,
        @Query("metacritic") metacritic: String = "50,100",
        @Query("page_size") pageSize: Int = 30,
        @Query("page") page: Int = 1
    ): GameResponseDto

    //da una lista di giochi in base ad'una stringa
    @GET("games")
    suspend fun searchGames(
        @Query("key") apiKey: String = BuildConfig.RAWG_API_KEY,
        @Query("search") query: String,
        @Query("page_size") pageSize: Int = 6
    ): GameResponseDto

    //prende un id di un gioco e restituisce i dettagli
    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") gameId: Int,
        @Query("key") apiKey: String = BuildConfig.RAWG_API_KEY
    ): GameDto

    //prende un id di un gioco e restituisce la serie/franchise
    @GET("games/{id}/game-series")
    suspend fun getGameSeries(
        @Path("id") gameId: Int,
        @Query("key") apiKey: String = BuildConfig.RAWG_API_KEY
    ): GameResponseDto
}