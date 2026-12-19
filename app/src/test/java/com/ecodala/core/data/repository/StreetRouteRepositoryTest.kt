package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.StreetRouteApi
import com.ecodala.core.data.remote.StreetRouteDto
import com.ecodala.core.data.remote.StreetRouteGeometry
import com.ecodala.core.data.remote.StreetRouteResponse
import com.ecodala.core.domain.model.RouteCoordinate
import com.ecodala.core.domain.model.RouteProfile
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StreetRouteRepositoryTest {
    @Test
    fun sendsAnApproximateOriginAndUsesTheRequestedProfile() = runTest {
        for ((profile, endpoint) in listOf(
            RouteProfile.Foot to ("foot" to "foot"),
            RouteProfile.Bike to ("bike" to "bike"),
            RouteProfile.Car to ("car" to "driving")
        )) {
            val api = object : StreetRouteApi {
                override suspend fun route(mode: String, profile: String, coordinates: String): StreetRouteResponse {
                    assertEquals(endpoint, mode to profile)
                    assertEquals("76.89,43.239;76.8971,43.2451", coordinates)
                    return StreetRouteResponse("Ok", listOf(StreetRouteDto(999.0, 120.0,
                        StreetRouteGeometry(listOf(listOf(76.89, 43.239), listOf(76.8971, 43.2451))))))
                }
            }
            val route = OsrmStreetRouteRepository(api).load(
                RouteCoordinate(43.23941, 76.88971), RouteCoordinate(43.2451, 76.8971), profile)
            assertEquals(RouteCoordinate(43.239, 76.89), route.points.first())
            assertEquals(999.0, route.distanceMeters, 0.0)
        }
    }

    @Test(expected = IOException::class)
    fun rejectsAnEmptyRoute() = runTest {
        val api = object : StreetRouteApi {
            override suspend fun route(mode: String, profile: String, coordinates: String) =
                StreetRouteResponse("NoRoute")
        }
        OsrmStreetRouteRepository(api).load(RouteCoordinate(43.2, 76.8), RouteCoordinate(43.3, 76.9), RouteProfile.Car)
        Unit
    }
}
