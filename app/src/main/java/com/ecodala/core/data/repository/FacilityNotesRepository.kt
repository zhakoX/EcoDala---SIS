package com.ecodala.core.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.EcoReportSeverity
import com.ecodala.core.domain.model.EcoReportStatus
import com.ecodala.core.domain.repository.FacilityNotesRepository
import com.google.firebase.auth.FirebaseAuth
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.first

private val Context.facilityNotes by preferencesDataStore("facility_notes")

class DataStoreFacilityNotesRepository(
    context: Context,
    private val auth: FirebaseAuth,
    moshi: Moshi
) : FacilityNotesRepository {
    private val store = context.applicationContext.facilityNotes
    private val adapter = moshi.adapter<List<EcoReport>>(
        Types.newParameterizedType(List::class.java, EcoReport::class.java)
    )

    private fun key() = stringPreferencesKey(checkNotNull(auth.currentUser?.uid))
    private fun decode(json: String?) = json?.let { adapter.fromJson(it) }.orEmpty()

    override suspend fun all(): List<EcoReport> {
        if (auth.currentUser == null) return emptyList()
        val key = key()
        return decode(store.data.first()[key])
    }

    override suspend fun add(
        name: String,
        address: String,
        latitude: Double,
        longitude: Double,
        issue: String,
        rating: Int
    ) {
        require(rating in 1..5 && issue.isNotBlank())
        val today = LocalDate.now().toString()
        val report = EcoReport(
            UUID.randomUUID().toString(), name, "", address, latitude, longitude, 0,
            "$issue · $rating/5", EcoReportStatus.Submitted, EcoReportSeverity.Low,
            auth.currentUser?.displayName.orEmpty(), today, 0, emptyList()
        )
        change { listOf(report) + it }
    }

    override suspend fun update(id: String, transform: (EcoReport) -> EcoReport) = change { notes ->
        check(notes.any { it.id == id })
        notes.map { if (it.id == id) transform(it) else it }
    }

    private suspend fun change(transform: (List<EcoReport>) -> List<EcoReport>) {
        val key = key()
        store.edit { prefs -> prefs[key] = adapter.toJson(transform(decode(prefs[key]))) }
    }
}
