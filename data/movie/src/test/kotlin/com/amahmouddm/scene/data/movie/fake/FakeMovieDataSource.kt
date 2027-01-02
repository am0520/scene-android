package com.amahmouddm.scene.data.movie.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieDataSource
import com.amahmouddm.scene.data.movie.MoviePage
import kotlinx.coroutines.CompletableDeferred

internal class FakeMovieDataSource(var outcome: Outcome<MoviePage, MovieLoadError>) :
    MovieDataSource {
    data class Request(
        val category: MovieCategory,
        val pageNumber: Int,
    )

    val requests = mutableListOf<Request>()
    var gate: CompletableDeferred<Unit>? = null
    val pageOutcomes = mutableMapOf<Request, Outcome<MoviePage, MovieLoadError>>()

    override suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
    ): Outcome<MoviePage, MovieLoadError> {
        val request = Request(category, pageNumber)
        requests += request
        gate?.await()
        return pageOutcomes[request] ?: if (pageNumber == 1) {
            outcome
        } else {
            Outcome.Failure(MovieLoadError.OTHER)
        }
    }
}
