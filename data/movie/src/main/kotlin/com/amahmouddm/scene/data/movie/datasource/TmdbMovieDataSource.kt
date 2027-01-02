package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.common.result.safeCall
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieDataSource
import com.amahmouddm.scene.data.movie.MoviePage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import javax.inject.Inject

private const val LAST_ALLOWED_PAGE_NUMBER = 500

internal class TmdbMovieDataSource @Inject constructor(private val client: HttpClient) :
    MovieDataSource {
    override suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
    ): Outcome<MoviePage, MovieLoadError> {
        val supportsPagination = category != MovieCategory.TRENDING_THIS_WEEK
        if (
            pageNumber !in 1..LAST_ALLOWED_PAGE_NUMBER ||
            (!supportsPagination && pageNumber != 1)
        ) {
            return Outcome.Failure(MovieLoadError.OTHER)
        }

        return safeCall(mapError = Exception::toMovieLoadError) {
            val path = when (category) {
                MovieCategory.TRENDING_THIS_WEEK -> "trending/movie/week"
                MovieCategory.NOW_PLAYING -> "movie/now_playing"
                MovieCategory.TOP_RATED -> "movie/top_rated"
            }
            val response = client.get(path) {
                if (supportsPagination) parameter("page", pageNumber)
            }.body<TmdbMoviesResponse>()

            // Preserve usable movies without assuming continuation when metadata is missing.
            val hasNextPage = supportsPagination &&
                response.pageNumber == pageNumber &&
                pageNumber < LAST_ALLOWED_PAGE_NUMBER &&
                response.totalPages?.let { pageNumber < it } == true

            MoviePage(
                movies = response.results.map(TmdbMovieDto::toMovie),
                hasNextPage = hasNextPage,
            )
        }
    }
}

private fun Exception.toMovieLoadError(): MovieLoadError {
    // Treat host resolution and routing failures as offline for the UI.
    val isOffline = generateSequence<Throwable>(this) { it.cause }.any { cause ->
        cause is UnknownHostException || cause is NoRouteToHostException
    }
    return if (isOffline) MovieLoadError.OFFLINE else MovieLoadError.OTHER
}
