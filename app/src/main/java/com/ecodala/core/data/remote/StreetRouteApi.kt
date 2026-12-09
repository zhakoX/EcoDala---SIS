package com.ecodala.core.data.remote

import androidx.annotation.Keep
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface StreetRouteApi {
    @Headers("User-Agent: EcoDala-Android/1.0")
    @GET("routed-{mode}/route/v1/{profile}/{coordinates}?overview=full&geometries=geojson&steps=false")
    suspend fun route(
        @Path("mode") mode: String,
        @Path("profile") profile: String,
        @Path("coordinates") coordinates: String
    ): StreetRouteResponse
}

@Keep
data class StreetRouteResponse(val code: String, val routes: List<StreetRouteDto> = emptyList())

@Keep
data class StreetRouteDto(val distance: Double, val duration: Double, val geometry: StreetRouteGeometry)

@Keep
data class StreetRouteGeometry(val coordinates: List<List<Double>>)
