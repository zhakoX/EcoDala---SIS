package com.ecodala.data.remote

// Selected entries from the Almaty Overpass response on 2026-11-23.
// © OpenStreetMap contributors, ODbL: https://www.openstreetmap.org/copyright
internal val almatyOfflineSnapshot = listOf(
    OverpassElement(
        type = "node", id = 5031928158L,
        lat = 43.2036366, lon = 76.8859767, center = null,
        tags = mapOf(
            "recycling:glass_bottles" to "yes",
            "recycling:paper" to "yes",
            "recycling:plastic" to "yes",
            "recycling_type" to "container",
        ),
    ),
    OverpassElement(
        type = "node", id = 9587422817L,
        lat = 43.2918282, lon = 76.953915, center = null,
        tags = mapOf(
            "name" to "KatAlmaty",
            "contact:phone" to "+7 707 890 7111",
            "opening_hours" to "Mo-Su 10:00-18:00",
            "recycling_type" to "centre",
        ),
    ),
    OverpassElement(
        type = "node", id = 10209438281L,
        lat = 43.2476955, lon = 76.8580024, center = null,
        tags = mapOf(
            "recycling:plastic" to "yes",
            "recycling_type" to "container",
        ),
    ),
    OverpassElement(
        type = "node", id = 11012403257L,
        lat = 43.2485333, lon = 76.9431574, center = null,
        tags = mapOf(
            "recycling:cans" to "yes",
            "recycling:cardboard" to "yes",
            "recycling:glass_bottles" to "yes",
            "recycling:paper" to "yes",
            "recycling:plastic_bottles" to "yes",
            "recycling_type" to "container",
        ),
    ),
    OverpassElement(
        type = "node", id = 12733211389L,
        lat = 43.2392165, lon = 76.9597504, center = null,
        tags = mapOf(
            "name" to "Sparklo",
            "recycling:plastic_bottles" to "yes",
            "recycling_type" to "container",
        ),
    ),
    OverpassElement(
        type = "node", id = 14122206602L,
        lat = 43.265163, lon = 76.9629197, center = null,
        tags = mapOf(
            "name" to "Пункт приёма вторсырья",
            "operator" to "Таза Казакстан",
            "recycling_type" to "centre",
        ),
    ),
    OverpassElement(
        type = "way", id = 1282507236L,
        lat = null, lon = null, center = OverpassCoordinates(43.258332, 76.9104203),
        tags = mapOf(
            "name" to "Ecosen",
            "addr:street" to "Улица Байзакова",
            "addr:housenumber" to "73/1",
            "opening_hours" to "We-Su 10:00-19:00",
            "recycling:cans" to "yes",
            "recycling:cardboard" to "yes",
            "recycling:glass" to "yes",
            "recycling:paper" to "yes",
            "recycling:plastic_bottles" to "yes",
            "recycling:plastic_packaging" to "yes",
            "recycling_type" to "centre",
        ),
    ),
    OverpassElement(
        type = "way", id = 1449334173L,
        lat = null, lon = null, center = OverpassCoordinates(43.234319, 76.9531119),
        tags = mapOf(
            "name" to "Алатауэковтор",
            "addr:place" to "Самал 1-й микрорайон",
            "opening_hours" to "Mo-Su 09:30-16:00",
            "recycling:cardboard" to "yes",
            "recycling:paper" to "yes",
            "recycling:plastic" to "yes",
            "recycling_type" to "centre",
        ),
    ),
)
