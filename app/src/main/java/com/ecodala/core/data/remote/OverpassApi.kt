package com.ecodala.core.data.remote

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface OverpassApi {
    @Headers("User-Agent: EcoDala-Android/1.0")
    @GET("api-as/interpreter")
    suspend fun query(@Query("data") query: String): OverpassResponse
}

data class OverpassResponse(
    val elements: List<OverpassElement>?,
    val remark: String?,
)

data class OverpassCoordinates(val lat: Double, val lon: Double)

data class OverpassElement(
    val type: String,
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val center: OverpassCoordinates?,
    val tags: Map<String, String>?,
)
