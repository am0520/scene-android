package com.amahmouddm.scene.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amahmouddm.scene.core.designsystem.preview.CompactLargeFontPreview
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.LandscapePreview
import com.amahmouddm.scene.core.designsystem.preview.WideDarkPreview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.feature.discover.api.DiscoverNavKey
import com.amahmouddm.scene.ui.SAppScaffold

@CompactPreview
@CompactLargeFontPreview
@LandscapePreview
@WideDarkPreview
@Composable
private fun SAppScaffoldPreview() {
    AppTheme {
        SAppScaffold(
            selectedRoute = DiscoverNavKey,
            shouldShowNavigation = true,
            onNavigate = {},
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Content")
            }
        }
    }
}
