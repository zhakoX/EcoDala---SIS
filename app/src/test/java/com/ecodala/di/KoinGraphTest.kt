package com.ecodala.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.ecodala.core.testing.MainDispatcherRule
import com.ecodala.data.dummy.DummyEcoData
import com.ecodala.data.remote.OverpassApi
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.data.repository.OverpassRecyclingPointsRepository
import com.ecodala.domain.model.RecyclingPoint
import com.ecodala.domain.repository.PointsEconomyRepository
import com.ecodala.domain.repository.RecyclingPointsRepository
import com.ecodala.presentation.map.MapViewModel
import com.ecodala.presentation.map.RecyclingPointDetailsViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.inject.Provider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify
import retrofit2.Retrofit
import java.util.concurrent.Executor
import java.util.concurrent.ScheduledExecutorService

@OptIn(ExperimentalCoroutinesApi::class)
class KoinGraphTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @OptIn(KoinExperimentalAPI::class)
    @Test fun verifyModules() {
        module { includes(networkModule, appModule) }.verify(
            injections = injectedParameters(
                definition<MapViewModel>(SavedStateHandle::class),
                definition<RecyclingPointDetailsViewModel>(String::class),
                // FirebaseAuth.getInstance() obtains these from the Firebase SDK.
                definition<FirebaseAuth>(
                    FirebaseApp::class, Provider::class, Executor::class, ScheduledExecutorService::class,
                ),
            ),
        )
    }

    @Test fun networkObjectsAreSharedAndMapAndDetailsResolveFromKoin() = runTest {
        val application = koinApplication { modules(networkModule, appModule) }
        val graph = application.koin
        val store = ViewModelStore()
        try {
            assertSame(graph.get<OkHttpClient>(), graph.get<OkHttpClient>())
            assertSame(graph.get<Retrofit>(), graph.get<Retrofit>())
            assertSame(graph.get<OverpassApi>(), graph.get<OverpassApi>())
            assertSame(graph.get<LocalEcoRepository>(), graph.get<PointsEconomyRepository>())
            val remote = graph.get<RecyclingPointsRepository>()
            assertTrue(remote is OverpassRecyclingPointsRepository)
            assertSame(remote, graph.get<RecyclingPointsRepository>())

            val point = DummyEcoData.recyclingPoints.first()
            graph.declare<RecyclingPointsRepository>(object : RecyclingPointsRepository {
                override suspend fun loadPoints(): List<RecyclingPoint> = listOf(point)
                override suspend fun findPoint(id: String): RecyclingPoint? = point.takeIf { it.id == id }
            })
            val map = graph.get<MapViewModel> { parametersOf(SavedStateHandle()) }
            store.put("map", map)
            val details = graph.get<RecyclingPointDetailsViewModel> {
                parametersOf(point.id)
            }
            store.put("details", details)
            advanceUntilIdle()
            assertEquals(listOf(point), map.uiState.value.allPoints)
            assertEquals(point, details.uiState.value.point)
        } finally {
            store.clear()
            application.close()
        }
    }
}
