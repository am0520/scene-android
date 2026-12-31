package com.amahmouddm.scene.feature.category.impl.di

import com.amahmouddm.scene.feature.category.impl.CategoryMovieLoader
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import kotlinx.coroutines.awaitCancellation

@Module
@InstallIn(ViewModelComponent::class)
internal object CategoryMovieLoaderModule {
    @Provides
    fun provideMovieLoader(): CategoryMovieLoader = CategoryMovieLoader { _, _, _ ->
        // Keep the route loading until the data layer supplies a real implementation.
        awaitCancellation()
    }
}
