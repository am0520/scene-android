package com.amahmouddm.scene.di

import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.network.TestNetworkEngine
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

internal fun movieTestEngine(): TestNetworkEngine = TestNetworkEngine().apply {
    MovieCategory.entries.forEach { category ->
        val path = when (category) {
            MovieCategory.TRENDING_THIS_WEEK -> "/trending/movie/week"
            MovieCategory.NOW_PLAYING -> "/movie/now_playing"
            MovieCategory.TOP_RATED -> "/movie/top_rated"
        }
        respondTo(path) {
            respond(
                content = responseFor(category),
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString(),
                ),
            )
        }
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
