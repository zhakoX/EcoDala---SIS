package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.StreetRouteApi
import java.io.IOException
import kotlin.math.round
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class RouteProfile(val service: String, val profile: String) {
    Car("car", "driving"),
    Bike("bike", "bike"),
    Foot("foot", "foot")
}

data class RouteCoordinate(val latitude: Double, val longitude: Double)
data class StreetRoute(val points: List<RouteCoordinate>, val distanceMeters: Double, val durationSeconds: Double)

class StreetRouteRepository(private val api: StreetRouteApi) {
    private val requests = Mutex()
    private var lastRequestNanos: Long? = null

    suspend fun load(origin: RouteCoordinate, destination: RouteCoordinate, profile: RouteProfile): StreetRoute =
        requests.withLock {
            lastRequestNanos?.let { last ->
                val elapsed = (System.nanoTime() - last) / 1_000_000L
                delay((1000L - elapsed).coerceAtLeast(0L))
            }
            // The public service receives an approximate origin and a public destination.
            val latitude = round(origin.latitude * 1000) / 1000
            val longitude = round(origin.longitude * 1000) / 1000
            lastRequestNanos = System.nanoTime()
            val result = api.route(profile.service, profile.profile,
                "$longitude,$latitude;${destination.longitude},${destination.latitude}")
            val route = result.routes.firstOrNull()?.takeIf { result.code == "Ok" }
                ?: throw IOException("No street route available.")
            val points = route.geometry.coordinates.mapNotNull { pair ->
                if (pair.size < 2) null else RouteCoordinate(pair[1], pair[0])
            }
            if (points.size < 2 || route.distance < 0 || route.duration < 0) {
                throw IOException("Incomplete routing response.")
            }
            StreetRoute(points, route.distance, route.duration)
        }
}
