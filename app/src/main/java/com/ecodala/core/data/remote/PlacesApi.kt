package com.ecodala.core.data.remote

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface PlacesApi {
    @GET("places/{topic}/{page}")
    suspend fun search(
        @Header("Authorization") session: String,
        @Path("topic") topic: String,
        @Path("page") page: Int
    ): PlacesPage
}

data class PlacesPage(val items: List<PlaceDto>, val more: Boolean, val unmatched: Boolean)

data class PlaceDto(
    val id: String,
    val name: String,
    val address: String?,
    val category: String,
    val lat: Double,
    val lon: Double
)
