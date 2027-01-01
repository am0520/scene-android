package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.common.result.safeCall
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieDataSource
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import javax.inject.Inject

internal class TmdbMovieDataSource @Inject constructor(private val client: HttpClient) :
    MovieDataSource {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<Movie>, MovieLoadError> = safeCall(
        mapError = Exception::toMovieLoadError,
    ) {
        val path = when (category) {
            MovieCategory.TRENDING_THIS_WEEK -> "trending/movie/week"
            MovieCategory.NOW_PLAYING -> "movie/now_playing"
            MovieCategory.TOP_RATED -> "movie/top_rated"
        }
        val response = client.get(path) {
            if (category != MovieCategory.TRENDING_THIS_WEEK) parameter("page", 1)
        }.body<TmdbMoviesResponse>()
        response.results.map(TmdbMovieDto::toMovie)
    }
}

private fun Exception.toMovieLoadError(): MovieLoadError {
    // Treat host resolution and routing failures as offline for the UI.
    val isOffline = generateSequence<Throwable>(this) { it.cause }.any { cause ->
        cause is UnknownHostException || cause is NoRouteToHostException
    }
    return if (isOffline) MovieLoadError.OFFLINE else MovieLoadError.OTHER
}
