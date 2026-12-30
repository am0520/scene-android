package com.amahmouddm.scene.feature.discover.impl.di

import com.amahmouddm.scene.core.common.ServerConfig
import com.amahmouddm.scene.feature.discover.impl.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object ServerConfigModule {
    @Provides
    fun provideServerConfig(): ServerConfig = ServerConfig.create(
        baseUrl = BuildConfig.TMDB_BASE_URL,
        accessToken = BuildConfig.TMDB_READ_ACCESS_TOKEN,
    )
}
