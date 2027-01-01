package com.amahmouddm.scene.feature.category.impl.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.data.movie.MovieRepository
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakePagedMovieRepository : MovieRepository {
    data class Request(
        val category: MovieCategory,
        val pageNumber: Int,
        val isRefresh: Boolean,
    )

    private data class Pending(
        val request: Request,
        val result: CompletableDeferred<Outcome<MoviePage, MovieLoadError>>,
    )

    private val pending = CopyOnWriteArrayList<Pending>()
    val requests: List<Request>
        get() = pending.map(Pending::request)

    private val firstPages = MovieCategory.entries.associateWith {
        MutableStateFlow<MoviePage?>(
            null,
        )
    }

    override fun observeFirstPage(category: MovieCategory): StateFlow<MoviePage?> =
        firstPages.getValue(category).asStateFlow()

    override suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
        isRefresh: Boolean,
    ): Outcome<MoviePage, MovieLoadError> {
        val result = CompletableDeferred<Outcome<MoviePage, MovieLoadError>>()
        pending.add(Pending(Request(category, pageNumber, isRefresh), result))
        return result.await().also { outcome ->
            if (pageNumber == 1 && outcome is Outcome.Success) {
                firstPages.getValue(category).value = outcome.data
            }
        }
    }

    fun succeed(
        index: Int,
        movies: List<Movie>,
        hasNextPage: Boolean = false,
    ) {
        pending[index].result.complete(Outcome.Success(MoviePage(movies, hasNextPage)))
    }

    fun fail(index: Int, error: MovieLoadError) {
        pending[index].result.complete(Outcome.Failure(error))
    }
}
