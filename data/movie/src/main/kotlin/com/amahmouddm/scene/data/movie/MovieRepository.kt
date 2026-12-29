package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

interface MovieRepository {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>
}

enum class MovieLoadError {
    OFFLINE,
    OTHER,
}

internal class DefaultMovieRepository @Inject constructor(
    private val dataSource: MovieDataSource,
) : MovieRepository {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<Movie>, MovieLoadError> = dataSource.getMovies(category)
}

@Module
@InstallIn(SingletonComponent::class)
internal interface MovieRepositoryModule {
    @Binds
    fun bindMovieRepository(repository: DefaultMovieRepository): MovieRepository

    @Binds
    fun bindMovieDataSource(dataSource: SampleMovieDataSource): MovieDataSource
}
