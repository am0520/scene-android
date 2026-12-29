package com.amahmouddm.scene.data.movie.di

import com.amahmouddm.scene.data.movie.DefaultMovieRepository
import com.amahmouddm.scene.data.movie.MovieDataSource
import com.amahmouddm.scene.data.movie.MovieRepository
import com.amahmouddm.scene.data.movie.tmdb.MovieTmdbDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface MovieRepositoryModule {
    @Binds
    fun bindMovieRepository(repository: DefaultMovieRepository): MovieRepository

    @Binds
    fun bindMovieDataSource(dataSource: MovieTmdbDataSource): MovieDataSource
}
