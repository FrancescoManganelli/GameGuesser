package com.example.gameguesser.data.remote

//lista di risposte dall'API
data class GameResponseDto(
    val results: List<GameDto>
)

//classe che contiene i dati provenienti dall'API
data class GameDto(
    val id: Int,
    val name: String,
    val released: String? = null,
    val background_image: String? = null,
    val metacritic: Int? = null,
    val parent_platforms: List<ParentPlatformWrapper>? = null,
    val genres: List<NameItem>? = null,
    val tags: List<TagItem>? = null,
    val developers: List<NameItem>? = null
)

//classi che permettono di creare liste dove ci sono più dati
data class ParentPlatformWrapper(val platform: NameItem)
data class NameItem(val name: String)
data class TagItem(val name: String, val language: String?)