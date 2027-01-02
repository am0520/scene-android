package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.common.ServerConfig
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.network.configureNetworkClient
import com.amahmouddm.scene.data.movie.MoviePage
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
import java.util.concurrent.atomic.AtomicInteger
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
                val expectedPageParameter = if (category == MovieCategory.TRENDING_THIS_WEEK) {
                    null
                } else {
                    "1"
                }
                assertEquals(expectedPageParameter, request.url.parameters["page"])
                respond(
                    content = """{"results":[]}""",
                    headers = jsonHeaders,
                )
            }.use { client ->
                // Act
                val result = TmdbMovieDataSource(client).getMoviePage(
                    category = category,
                    pageNumber = 1,
                )

                // Assert
                assertEquals(Outcome.Success(MoviePage(emptyList())), result)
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
                      "total_pages": 2,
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
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.NOW_PLAYING,
                pageNumber = 1,
            )

            // Assert
            assertEquals(
                Outcome.Success(
                    MoviePage(
                        movies = listOf(
                            Movie(
                                id = 12,
                                title = "Night Train",
                                originalTitle = "Original Night Train",
                                year = "2026",
                                posterUrl = "https://image.tmdb.org/t/p/w500/night.jpg",
                            ),
                            Movie(id = 7),
                        ),
                        hasNextPage = true,
                    ),
                ),
                result,
            )
        }
    }

    @Test
    fun `paged categories request the supplied page number`() = runTest {
        // Arrange
        listOf(MovieCategory.NOW_PLAYING, MovieCategory.TOP_RATED).forEach { category ->
            client { request ->
                assertEquals("2", request.url.parameters["page"])
                respond(
                    content = """{"page":2,"total_pages":3,"results":[{"id":21}]}""",
                    headers = jsonHeaders,
                )
            }.use { client ->
                // Act
                val result = TmdbMovieDataSource(client).getMoviePage(
                    category = category,
                    pageNumber = 2,
                )

                // Assert
                assertEquals(
                    Outcome.Success(MoviePage(movies = listOf(Movie(21)), hasNextPage = true)),
                    result,
                )
            }
        }
    }

    @Test
    fun `the final page reports no next page`() = runTest {
        // Arrange
        client {
            respond(
                content = """{"page":5,"total_pages":5,"results":[{"id":1}]}""",
                headers = jsonHeaders,
            )
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.TOP_RATED,
                pageNumber = 5,
            )

            // Assert
            assertEquals(Outcome.Success(MoviePage(listOf(Movie(1)))), result)
        }
    }

    @Test
    fun `page 500 reports no next page`() = runTest {
        // Arrange
        client { request ->
            assertEquals("500", request.url.parameters["page"])
            respond(
                content = """{"page":500,"total_pages":600,"results":[{"id":1}]}""",
                headers = jsonHeaders,
            )
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.TOP_RATED,
                pageNumber = 500,
            )

            // Assert
            assertEquals(Outcome.Success(MoviePage(listOf(Movie(1)))), result)
        }
    }

    @Test
    fun `Trending stops after one weekly response`() = runTest {
        // Arrange
        client { request ->
            assertEquals(null, request.url.parameters["page"])
            respond(
                content = """{"page":1,"total_pages":5,"results":[{"id":1}]}""",
                headers = jsonHeaders,
            )
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.TRENDING_THIS_WEEK,
                pageNumber = 1,
            )

            // Assert
            assertEquals(Outcome.Success(MoviePage(listOf(Movie(1)))), result)
        }
    }

    @Test
    fun `missing pagination metadata preserves movie content`() = runTest {
        // Arrange
        listOf(
            """{"results":[{"id":1}]}""",
            """{"page":1,"results":[{"id":1}]}""",
            """{"total_pages":3,"results":[{"id":1}]}""",
        ).forEach { response ->
            client {
                respond(content = response, headers = jsonHeaders)
            }.use { client ->
                // Act
                val result = TmdbMovieDataSource(client).getMoviePage(
                    category = MovieCategory.TOP_RATED,
                    pageNumber = 1,
                )

                // Assert
                assertEquals(Outcome.Success(MoviePage(listOf(Movie(1)))), result)
            }
        }
    }

    @Test
    fun `unsupported page requests are not sent`() = runTest {
        // Arrange
        val requestCount = AtomicInteger()
        client {
            requestCount.incrementAndGet()
            respond(content = "{}", status = HttpStatusCode.BadRequest)
        }.use { client ->
            val dataSource = TmdbMovieDataSource(client)

            // Act
            val trending = dataSource.getMoviePage(
                category = MovieCategory.TRENDING_THIS_WEEK,
                pageNumber = 2,
            )
            val beyondLimit = dataSource.getMoviePage(
                category = MovieCategory.TOP_RATED,
                pageNumber = 501,
            )

            // Assert
            assertEquals(Outcome.Failure(MovieLoadError.OTHER), trending)
            assertEquals(Outcome.Failure(MovieLoadError.OTHER), beyondLimit)
            assertEquals(0, requestCount.get())
        }
    }

    @Test
    fun `HTTP failure returns other error`() = runTest {
        // Arrange
        client {
            respond(content = "{}", status = HttpStatusCode.Unauthorized)
        }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.TOP_RATED,
                pageNumber = 1,
            )

            // Assert
            assertEquals(Outcome.Failure(MovieLoadError.OTHER), result)
        }
    }

    @Test
    fun `unreachable host returns offline error`() = runTest {
        // Arrange
        client { throw UnknownHostException("test") }.use { client ->
            // Act
            val result = TmdbMovieDataSource(client).getMoviePage(
                category = MovieCategory.TOP_RATED,
                pageNumber = 1,
            )

            // Assert
            assertEquals(Outcome.Failure(MovieLoadError.OFFLINE), result)
        }
    }

    private fun client(handler: MockRequestHandler): HttpClient = HttpClient(MockEngine(handler)) {
        configureNetworkClient(ServerConfig.create("https://api.themoviedb.org/3/", "test-token"))
    }
}
