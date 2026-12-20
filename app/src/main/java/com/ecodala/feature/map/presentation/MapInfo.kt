package com.ecodala.feature.map.presentation

import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecodala.core.domain.model.*
import com.ecodala.core.settings.AppSettingsStore
import android.os.SystemClock
import com.google.android.gms.location.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

internal fun mapText(en: String, ru: String, kk: String) = when (AppSettingsStore.settings.value.appLanguageTag.substringBefore("-")) {
    "ru" -> ru
    "kk" -> kk
    else -> en
}

internal fun distanceLabel(meters: Int?) = meters?.let {
    val distance = if (it < 1000) "$it " + mapText("m", "м", "м")
    else "%.1f ".format(it / 1000.0) + mapText("km", "км", "км")
    mapText("Direct", "Напрямую", "Тікелей") + " · " + distance
} ?: "—"

@Composable
@android.annotation.SuppressLint("MissingPermission")
internal fun rememberMapFix(): android.location.Location? {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val settings by AppSettingsStore.settings.collectAsStateWithLifecycle()
    var fix by remember { mutableStateOf<android.location.Location?>(null) }
    LaunchedEffect(owner, settings.locationEnabled) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val client = LocationServices.getFusedLocationProviderClient(context)
            var active = false
            fun allowed() = settings.locationEnabled && context.hasLocationPermission() && context.isDeviceLocationEnabled()
            fun fresh(location: android.location.Location) =
                SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos in 0L..120_000_000_000L &&
                    location.latitude in -90.0..90.0 && location.longitude in -180.0..180.0
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    if (active && allowed()) fix = result.lastLocation?.takeIf(::fresh)
                }
            }
            try {
                while (true) {
                    if (!allowed()) {
                        if (active) client.removeLocationUpdates(callback)
                        active = false
                        fix = null
                    } else if (!active) {
                        active = true
                        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000L).build()
                        try {
                            client.requestLocationUpdates(request, callback, android.os.Looper.getMainLooper())
                                .addOnFailureListener { active = false }
                        } catch (_: SecurityException) {
                            active = false
                            fix = null
                        }
                    }
                    if (fix?.let(::fresh) == false) fix = null
                    kotlinx.coroutines.delay(2000)
                }
            } finally {
                active = false
                client.removeLocationUpdates(callback)
                fix = null
            }
        }
    }
    return fix.takeIf { settings.locationEnabled }
}

@Composable
internal fun MapInfo(id: String, lat: Double, lon: Double, facts: MapFacts?) {
    val fix = rememberMapFix()
    val isDgis = facts?.source == "2gis" || id.startsWith("2gis-")
    Text(
        if (isDgis) mapText("Source: 2GIS", "Источник: 2ГИС", "Дереккөз: 2ГИС")
        else "© OpenStreetMap contributors · $id"
    )
    Text("$lat, $lon")
    if (!isDgis && !id.startsWith("osm-node-")) Text(mapText("Approximate centre", "Примерный центр объекта", "Шамамен ортасы"))
    Text(distanceLabel(fix?.let { MapPosition(it.latitude, it.longitude).metersTo(MapPosition(lat, lon)) }))
    facts ?: return
    fun answer(value: Boolean?) = when (value) {
        true -> mapText("Yes", "Да", "Иә")
        false -> mapText("No", "Нет", "Жоқ")
        null -> "—"
    }
    if (!isDgis || facts.free != null) {
        Text(mapText("Free", "Бесплатно", "Тегін") + " · " + answer(facts.free))
    }
    if (!isDgis || facts.access != null) {
        val access = when (facts.access) {
            "customers" -> mapText("Customers only", "Только для клиентов", "Тек клиенттерге")
            else -> facts.access ?: "—"
        }
        Text(mapText("Access", "Доступ", "Қолжетімділік") + " · " + access)
    }
    if (!isDgis || facts.wheelchair != null || facts.limited) {
        Text("♿ · " + if (facts.limited) mapText("Limited", "Ограничен", "Шектеулі") else answer(facts.wheelchair))
    }
    when (facts.category) {
        MapCategory.Toilet -> if (!isDgis || facts.changingTable != null) {
            Text(mapText("Changing table", "Пеленальный стол", "Жөргек ауыстыру үстелі") + " · " + answer(facts.changingTable))
        }
        MapCategory.Water -> {
            if (!isDgis || facts.bottleRefill != null) {
                Text(mapText("Bottle refill", "Набрать в бутылку", "Бөтелкеге құю") + " · " + answer(facts.bottleRefill))
            }
            Text(
                if (isDgis) mapText(
                    "2GIS drinking fountain. Water quality is not independently verified.",
                    "Питьевой фонтан по данным 2ГИС. Качество воды не проверялось.",
                    "2ГИС дерегі бойынша ауыз су бұрқағы. Су сапасы тексерілмеген."
                )
                else mapText(
                    "OSM label only. Water safety is unconfirmed.",
                    "Это метка OSM. Безопасность воды не подтверждена.",
                    "OSM белгісі. Су қауіпсіздігі расталмаған."
                )
            )
        }
        MapCategory.Recycling -> {
            facts.recyclingType?.let { Text(it) }
            if (facts.acceptsClothes) {
                Text(mapText("Accepts clothes", "Принимает одежду", "Киім қабылдайды"))
            }
        }
    }
}

internal fun android.content.Context.directions(lat: Double, lon: Double) {
    val target = android.net.Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon")
    try {
        startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, target))
    } catch (_: android.content.ActivityNotFoundException) {
        android.widget.Toast.makeText(this, mapText("No maps app or browser", "Нет карт или браузера", "Карта немесе браузер жоқ"),
            android.widget.Toast.LENGTH_LONG).show()
    }
}
