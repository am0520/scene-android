package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.common.result.Outcome
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import javax.inject.Inject

internal interface DiscoverRepository {
    suspend fun getMovies(category: MovieCategory): Outcome<List<DiscoverMovie>, DiscoverLoadError>
}

internal enum class DiscoverLoadError {
    OFFLINE,
    OTHER,
}

internal class SampleDiscoverRepository @Inject constructor() : DiscoverRepository {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<DiscoverMovie>, DiscoverLoadError> =
        Outcome.Success(sampleMoviesFor(category))
}

@Module
@InstallIn(ViewModelComponent::class)
internal interface DiscoverRepositoryModule {
    @Binds
    fun bindDiscoverRepository(repository: SampleDiscoverRepository): DiscoverRepository
}
