package com.ecodala.core.domain.model

enum class RouteProfile(val service: String, val profile: String) {
    Car("car", "driving"),
    Taxi("car", "driving"),
    Bike("bike", "bike"),
    Scooter("bike", "bike"),
    Motorcycle("car", "driving"),
    PublicTransport("foot", "foot"),
    Foot("foot", "foot")
}

data class RouteCoordinate(val latitude: Double, val longitude: Double)
data class StreetRoute(val points: List<RouteCoordinate>, val distanceMeters: Double, val durationSeconds: Double)
