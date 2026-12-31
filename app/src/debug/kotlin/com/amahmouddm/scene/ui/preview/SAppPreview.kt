package com.amahmouddm.scene.ui.preview

import androidx.compose.runtime.Composable
import com.amahmouddm.scene.core.designsystem.preview.CompactLargeFontPreview
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.LandscapePreview
import com.amahmouddm.scene.core.designsystem.preview.WideDarkPreview
import com.amahmouddm.scene.ui.SApp

@CompactPreview
@CompactLargeFontPreview
@LandscapePreview
@WideDarkPreview
@Composable
private fun SAppPreview() {
    SApp()
}
