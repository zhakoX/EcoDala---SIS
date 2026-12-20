package com.ecodala.core.data.remote

import com.ecodala.core.domain.model.MapCategory
import com.ecodala.core.domain.model.MapPosition
import org.junit.Assert.*
import org.junit.Test

class MapFactsTest {
    @Test fun realZeroAndMissingAreDifferent() {
        val p = MapPosition(43.25, 76.92)
        val absent: MapPosition? = null
        assertNull(absent?.metersTo(p))
        assertEquals(0, p.metersTo(p))
        assertEquals(1112, p.metersTo(MapPosition(43.26, 76.92)))
    }

    @Test fun unknownIsNotFalse() {
        val tags = mapOf("amenity" to "toilets")
        val f = requireNotNull(OsmFacts.facts(tags, MapCategory.Toilet))
        assertNull(f.free)
        assertNull(f.wheelchair)
        assertNull(f.changingTable)
        assertNull(OsmFacts.facts(tags + ("access" to "private"), MapCategory.Toilet))
        assertEquals(true, OsmFacts.facts(tags + ("fee" to "no"), MapCategory.Toilet)?.free)
        assertEquals(false, OsmFacts.facts(tags + ("fee" to "yes"), MapCategory.Toilet)?.free)
    }

    @Test fun unmarkedFountainIsNotDrinkingWater() {
        val tags = mapOf("amenity" to "fountain")
        assertNull(OsmFacts.facts(tags, MapCategory.Water))
        assertNull(OsmFacts.facts(mapOf("amenity" to "drinking_water","drinking_water" to "no"), MapCategory.Water))
        val marked = tags + ("drinking_water" to "yes")
        assertNotNull(OsmFacts.facts(marked, MapCategory.Water))
        assertNull(OsmFacts.facts(marked, MapCategory.Water)?.bottleRefill)
        assertEquals(true, OsmFacts.facts(marked + ("bottle" to "yes"), MapCategory.Water)?.bottleRefill)
    }

    @Test fun waterQueryIncludesBothSources() {
        val q = OsmFacts.query(MapCategory.Water, MapPosition(43.12,76.75), MapPosition(43.38,77.1))
        assertTrue(q.contains("""["drinking_water"="yes"]"""))
        assertTrue(q.contains("""["amenity"="drinking_water"]"""))
    }

    @Test fun limitedIsDistinctAndCoordinatesMustBeComplete() {
        val tags = mapOf("amenity" to "toilets", "wheelchair" to "limited", "changing_table" to "yes")
        val facts = requireNotNull(OsmFacts.facts(tags, MapCategory.Toilet))
        assertTrue(facts.limited)
        assertNull(facts.wheelchair)
        assertEquals(true, facts.changingTable)
        val node = OverpassElement("node", 1, 91.0, 76.9, OverpassCoordinates(43.2, 76.9), tags)
        assertNull(OsmFacts.position(node))
        assertNull(OsmFacts.position(node.copy(lat = null)))
        assertEquals(MapPosition(43.2, 76.9), OsmFacts.position(node.copy(type = "way")))
    }
}
