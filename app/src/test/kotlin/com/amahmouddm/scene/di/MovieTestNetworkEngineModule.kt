package com.amahmouddm.scene.di

import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.network.di.NetworkEngineFactoryModule
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkEngineFactoryModule::class],
)
internal object MovieTestNetworkEngineModule {
    @Provides
    fun provideNetworkEngineFactory(): HttpClientEngineFactory<HttpClientEngineConfig> =
        object : HttpClientEngineFactory<MockEngineConfig> {
            override fun create(block: MockEngineConfig.() -> Unit): HttpClientEngine =
                MockEngine(
                    MockEngineConfig().apply {
                        block()
                        addHandler { request ->
                            val category = when (request.url.encodedPath) {
                                "/3/trending/movie/week" -> MovieCategory.TRENDING_THIS_WEEK
                                "/3/movie/now_playing" -> MovieCategory.NOW_PLAYING
                                "/3/movie/top_rated" -> MovieCategory.TOP_RATED
                                else -> error("Unexpected request: ${request.url.encodedPath}")
                            }
                            respond(
                                content = responseFor(category),
                                headers = headersOf(
                                    HttpHeaders.ContentType,
                                    ContentType.Application.Json.toString(),
                                ),
                            )
                        }
                    },
                )
        }
}

private fun responseFor(category: MovieCategory): String = buildJsonObject {
    putJsonArray("results") {
        sampleMoviesFor(category).forEach { movie ->
            addJsonObject {
                put("id", movie.id)
                put("title", movie.title)
                put("release_date", "${movie.year}-01-01")
            }
        }
    }
}.toString()
