package com.amahmouddm.scene.di

import com.amahmouddm.scene.BuildConfig
import com.amahmouddm.scene.core.common.ServerConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object ServerConfigModule {
    @Provides
    fun provideServerConfig(): ServerConfig = ServerConfig.create(
        baseUrl = "https://api.themoviedb.org/3/",
        accessToken = BuildConfig.TMDB_READ_ACCESS_TOKEN,
    )
}
