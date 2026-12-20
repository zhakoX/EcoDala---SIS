package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.WaterStation

interface FacilitiesRepository {
    suspend fun toilets(area: MapArea = MapArea.Almaty): MapSnapshot<Biotoilet>
    suspend fun waterStations(area: MapArea = MapArea.Almaty): MapSnapshot<WaterStation>
    suspend fun toilet(id: String): Biotoilet?
    suspend fun waterStation(id: String): WaterStation?
}
