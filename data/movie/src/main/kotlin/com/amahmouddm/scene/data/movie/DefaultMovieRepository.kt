package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class DefaultMovieRepository @Inject constructor(
    private val dataSource: MovieDataSource,
) : MovieRepository {
    private val firstPages = MovieCategory.entries.associateWith {
        MutableStateFlow<MoviePage?>(
            null,
        )
    }
    private val firstPageLocks = MovieCategory.entries.associateWith { Mutex() }

    override fun observeFirstPage(category: MovieCategory): StateFlow<MoviePage?> =
        firstPages.getValue(category).asStateFlow()

    override suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
        isRefresh: Boolean,
    ): Outcome<MoviePage, MovieLoadError> {
        require(pageNumber > 0)
        require(!isRefresh || pageNumber == 1)

        if (pageNumber != 1) return dataSource.getMoviePage(category, pageNumber)

        return firstPageLocks.getValue(category).withLock {
            val firstPage = firstPages.getValue(category)
            if (!isRefresh) {
                firstPage.value?.let { return@withLock Outcome.Success(it) }
            }

            val outcome = dataSource.getMoviePage(category, pageNumber)
            currentCoroutineContext().ensureActive()
            if (outcome is Outcome.Success) firstPage.value = outcome.data
            outcome
        }
    }
}
