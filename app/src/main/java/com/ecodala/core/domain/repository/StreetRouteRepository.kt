package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.RouteCoordinate
import com.ecodala.core.domain.model.RouteProfile
import com.ecodala.core.domain.model.StreetRoute

interface StreetRouteRepository {
    suspend fun load(origin: RouteCoordinate, destination: RouteCoordinate, profile: RouteProfile): StreetRoute
}
