package com.ecodala.feature.map.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun PlacesSearch(close: () -> Unit, model: PlacesViewModel = koinViewModel()) {
    val state by model.ui.collectAsStateWithLifecycle()
    val links = LocalUriHandler.current
    val topics = linkedMapOf(
        "recycling" to mapText("Recycling", "Приём вторсырья", "Қайта өңдеу"),
        "battery" to mapText("Batteries", "Приём батареек", "Батарея қабылдау"),
        "electronics" to mapText("Electronics", "Утилизация электроники", "Электроника"),
        "plastic" to mapText("Plastic", "Приём пластика", "Пластик"),
        "paper" to mapText("Paper", "Приём макулатуры", "Қағаз"),
        "glass" to mapText("Glass", "Приём стекла", "Шыны"),
        "clothes" to mapText("Clothing donation", "Приём одежды", "Киім қабылдау"),
        "toilet" to mapText("Public toilets", "Общественные туалеты", "Қоғамдық дәретханалар"),
        "water" to mapText("Drinking fountains", "Питьевые фонтанчики", "Ауыз су бұрқақтары")
    )
    var expanded by remember { mutableStateOf(false) }
    var linkError by remember { mutableStateOf(false) }
    fun open(url: String) {
        linkError = runCatching { links.openUri(url) }.isFailure
    }
    fun dismiss() {
        model.reset()
        close()
    }
    Dialog(onDismissRequest = ::dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().padding(horizontal = 20.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = ::dismiss) { Text(mapText("Back", "Назад", "Артқа")) }
                    TextButton(onClick = { open("http://dev.2gis.ru") }) { Text("2ГИС") }
                }
                if (linkError) Text(mapText("Browser unavailable", "Нет браузера", "Браузер жоқ"))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text(mapText("Almaty", "Алматы", "Алматы"), style = MaterialTheme.typography.headlineMedium)
                        Text(mapText("2GIS directory · Demo", "Справочник 2ГИС · Демо", "2ГИС анықтамалығы · Демо"))
                    }
                    item {
                        Box {
                            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(topics.getValue(state.topic) + "  ▾")
                            }
                            DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                                topics.forEach { (id, title) ->
                                    DropdownMenuItem(text = { Text(title) }, onClick = {
                                        expanded = false
                                        if (state.topic != id) model.reset(id)
                                    })
                                }
                            }
                        }
                        Text(mapText("Up to 3 API calls per page", "До 3 запросов API на страницу",
                            "Әр бетке 3 сұрауға дейін"), style = MaterialTheme.typography.bodySmall)
                        if (state.topic == "water") Text(mapText("Water quality is unconfirmed.",
                            "Безопасность воды не подтверждена.", "Су сапасы расталмаған."))
                    }
                    items(state.items, key = { it.id }) { place ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(place.name, style = MaterialTheme.typography.titleMedium)
                                Text(place.category, color = MaterialTheme.colorScheme.primary)
                                Text(place.address?.takeIf { it.isNotBlank() } ?: "${place.lat}, ${place.lon}")
                                TextButton(onClick = { open("https://2gis.kz/almaty/firm/${place.id}") }) {
                                    Text(mapText("Open in 2GIS", "Открыть в 2ГИС", "2ГИС ішінде ашу"))
                                }
                            }
                        }
                    }
                    item {
                        if (state.page > 0 && state.error == null) {
                            Text(mapText("Pages checked", "Проверено страниц", "Тексерілген беттер") + " · " + state.page,
                                style = MaterialTheme.typography.labelMedium)
                        }
                        state.message()?.let { Text(it) }
                        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        else if (state.more) Button(onClick = model::next, modifier = Modifier.fillMaxWidth()) {
                            Text(when {
                                state.error != null -> mapText("Retry", "Повторить", "Қайталау")
                                state.page == 0 -> mapText("Search", "Найти", "Іздеу")
                                else -> mapText("Load more", "Показать ещё", "Тағы көрсету")
                            })
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

private fun PlacesState.message() = when (error) {
    422 -> mapText("Region unavailable", "Регион не определён", "Аймақ анықталмады")
    424 -> mapText("No exact category", "Точная рубрика не найдена", "Нақты санат табылмады")
    429 -> mapText("Limit reached. Try later.", "Лимит запросов. Попробуйте позже.", "Сұрау шегі. Кейін қайталаңыз.")
    401, 403 -> mapText("Check access", "Проверьте доступ к API и сеанс", "API рұқсатын тексеріңіз")
    0, 503 -> mapText("Start the local bridge and check the connection.",
        "Запустите локальный посредник и проверьте соединение.", "Жергілікті сервер мен желіні тексеріңіз.")
    null -> if (page > 0 && items.isEmpty()) mapText("No matches on the pages checked",
        "На проверенных страницах нет совпадений", "Тексерілген беттерде сәйкестік жоқ") else null
    else -> mapText("Search unavailable", "Поиск недоступен", "Іздеу қолжетімсіз")
}
