package com.amahmouddm.scene.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.amahmouddm.scene.core.designsystem.preview.CompactLargeFontPreview
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.LandscapePreview
import com.amahmouddm.scene.core.designsystem.preview.WideDarkPreview
import com.amahmouddm.scene.feature.category.impl.navigation.CategoryEntryModule
import com.amahmouddm.scene.feature.discover.impl.navigation.DiscoverEntryModule
import com.amahmouddm.scene.navigation.PlaceholderEntryModule
import com.amahmouddm.scene.ui.SApp

@CompactPreview
@CompactLargeFontPreview
@LandscapePreview
@WideDarkPreview
@Composable
private fun SAppPreview() {
    val entryBuilders = remember {
        setOf(
            DiscoverEntryModule.provideDiscoverEntry(),
            CategoryEntryModule.provideCategoryEntry(),
            PlaceholderEntryModule.providePlaceholderEntries(),
        )
    }
    SApp(entryBuilders = entryBuilders)
}
