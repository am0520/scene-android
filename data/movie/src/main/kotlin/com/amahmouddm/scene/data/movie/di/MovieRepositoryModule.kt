package com.amahmouddm.scene.data.movie.di

import com.amahmouddm.scene.data.movie.DefaultMovieRepository
import com.amahmouddm.scene.data.movie.MovieDataSource
import com.amahmouddm.scene.data.movie.MovieRepository
import com.amahmouddm.scene.data.movie.datasource.TmdbMovieDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MovieRepositoryModule {
    @Binds
    @Singleton
    internal abstract fun bindMovieRepository(repository: DefaultMovieRepository): MovieRepository

    @Binds
    internal abstract fun bindMovieDataSource(dataSource: TmdbMovieDataSource): MovieDataSource
}
