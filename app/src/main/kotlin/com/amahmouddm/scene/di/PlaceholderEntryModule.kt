package com.amahmouddm.scene.di

import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.ui.PlaceholderEntryBuilder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityComponent::class)
internal abstract class PlaceholderEntryModule {
    @Binds
    @IntoSet
    abstract fun bindEntryBuilder(builder: PlaceholderEntryBuilder): EntryBuilder
}
