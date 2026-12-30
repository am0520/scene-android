package com.amahmouddm.scene.di

import com.amahmouddm.scene.ui.AppContent
import com.amahmouddm.scene.ui.DefaultAppContent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object AppContentModule {
    @Provides
    fun provideAppContent(): AppContent = DefaultAppContent
}
