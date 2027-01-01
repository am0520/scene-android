package com.amahmouddm.scene.feature.category.impl.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.feature.category.impl.CategoryMovieLoader
import com.amahmouddm.scene.feature.category.impl.CategoryMoviePage
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CompletableDeferred

internal class FakeCategoryMovieLoader : CategoryMovieLoader {
    data class Request(
        val category: MovieCategory,
        val pageNumber: Int,
        val isRefresh: Boolean,
    )

    private data class Pending(
        val request: Request,
        val result: CompletableDeferred<Outcome<CategoryMoviePage, MovieLoadError>>,
    )

    private val pending = CopyOnWriteArrayList<Pending>()
    val requests: List<Request>
        get() = pending.map(Pending::request)

    override suspend fun load(
        category: MovieCategory,
        pageNumber: Int,
        isRefresh: Boolean,
    ): Outcome<CategoryMoviePage, MovieLoadError> {
        val result = CompletableDeferred<Outcome<CategoryMoviePage, MovieLoadError>>()
        pending.add(Pending(Request(category, pageNumber, isRefresh), result))
        return result.await()
    }

    fun succeed(
        index: Int,
        movies: List<Movie>,
        hasNextPage: Boolean = false,
    ) {
        pending[index].result.complete(Outcome.Success(CategoryMoviePage(movies, hasNextPage)))
    }

    fun fail(index: Int, error: MovieLoadError) {
        pending[index].result.complete(Outcome.Failure(error))
    }
}
