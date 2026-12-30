package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.common.ServerConfig
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.network.configureNetworkClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.net.UnknownHostException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TmdbMovieDataSourceTest {
    private val jsonHeaders = headersOf(
        HttpHeaders.ContentType,
        ContentType.Application.Json.toString(),
    )

    @Test
    fun `each category requests its endpoint`() = runTest {
        // Arrange
        val paths = mapOf(
            MovieCategory.TRENDING_THIS_WEEK to "/3/trending/movie/week",
            MovieCategory.NOW_PLAYING to "/3/movie/now_playing",
            MovieCategory.TOP_RATED to "/3/movie/top_rated",
        )
        paths.forEach { (category, path) ->
            client { request ->
                // Assert
                assertEquals(HttpMethod.Get, request.method)
                assertEquals(path, request.url.encodedPath)
                assertEquals("Bearer test-token", request.headers[HttpHeaders.Authorization])
                val page = if (category == MovieCategory.TRENDING_THIS_WEEK) null else "1"
                assertEquals(page, request.url.parameters["page"])
                respond(
                    content = """{"results":[]}""",
                    headers = jsonHeaders,
                )
            }.use { client ->
                // Act
                val result = TmdbMovieDataSource(client).getMovies(category)

                // Assert
                assertEquals(Outcome.Success(emptyList<Movie>()), result)
            }
        }
    }

    @Test
    fun `movie results map in source order`() = runTest {
        // Arrange
        client {
            respond(
                content = """
                    {
                      "page": 1,
                      "results": [
                        {
                          "id": 12,
                          "title": "Night Train",
                          "original_title": "Original Night Train",
                          "release_date": "2026-07-15",
                          "poster_path": "/night.jpg",
                          "ignored_field": true
                        },
                        {"id": 7, "release_date": "invalid", "poster_path": ""}
                      ]
                    }
                """.trimIndent(),
                headers = jsonHeaders,
            )
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMovies(MovieCategory.NOW_PLAYING)

            // Assert
            assertEquals(
                Outcome.Success(
                    listOf(
                        Movie(
                            id = 12,
                            title = "Night Train",
                            originalTitle = "Original Night Train",
                            year = "2026",
                            posterUrl = "https://image.tmdb.org/t/p/w500/night.jpg",
                        ),
                        Movie(id = 7),
                    ),
                ),
                result,
            )
        }
    }

    @Test
    fun `HTTP failure returns other error`() = runTest {
        // Arrange
        client {
            respond(content = "{}", status = HttpStatusCode.Unauthorized)
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMovies(MovieCategory.TOP_RATED)

            // Assert
            assertEquals(Outcome.Failure(MovieLoadError.OTHER), result)
        }
    }

    @Test
    fun `unreachable host returns offline error`() = runTest {
        // Arrange
        client { throw UnknownHostException("test") }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMovies(MovieCategory.TOP_RATED)

            // Assert
            assertEquals(Outcome.Failure(MovieLoadError.OFFLINE), result)
        }
    }

    private fun client(handler: MockRequestHandler): HttpClient = HttpClient(MockEngine(handler)) {
        configureNetworkClient(ServerConfig.create("https://api.themoviedb.org/3/", "test-token"))
    }
}
