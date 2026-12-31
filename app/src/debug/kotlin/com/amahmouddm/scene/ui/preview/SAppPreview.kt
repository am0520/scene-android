package com.amahmouddm.scene.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.amahmouddm.scene.core.designsystem.preview.CompactLargeFontPreview
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.LandscapePreview
import com.amahmouddm.scene.core.designsystem.preview.WideDarkPreview
import com.amahmouddm.scene.feature.category.impl.CategoryEntryBuilder
import com.amahmouddm.scene.feature.discover.impl.DiscoverEntryBuilder
import com.amahmouddm.scene.ui.PlaceholderEntryBuilder
import com.amahmouddm.scene.ui.SApp

@CompactPreview
@CompactLargeFontPreview
@LandscapePreview
@WideDarkPreview
@Composable
private fun SAppPreview() {
    val entryBuilders = remember {
        setOf(
            DiscoverEntryBuilder(),
            CategoryEntryBuilder(),
            PlaceholderEntryBuilder(),
        )
    }
    SApp(entryBuilders = entryBuilders)
}
