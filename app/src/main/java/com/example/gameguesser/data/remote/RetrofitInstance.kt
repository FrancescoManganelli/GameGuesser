package com.example.gameguesser.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//configura un retrofit2 che effettua le chiamate all'API
object RetrofitInstance {
    private const val BASE_URL = "https://api.rawg.io/api/"

    val api: RawgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RawgApiService::class.java)
    }
}