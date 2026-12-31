package com.amahmouddm.scene.feature.category.impl.di

import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.feature.category.impl.CategoryEntryBuilder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityComponent::class)
internal abstract class CategoryEntryModule {
    @Binds
    @IntoSet
    abstract fun bindEntryBuilder(builder: CategoryEntryBuilder): EntryBuilder
}
