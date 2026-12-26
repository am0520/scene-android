package com.amahmouddm.scene.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import com.amahmouddm.scene.ui.SApp

@Preview(
    name = "Compact bar",
    widthDp = 411,
    heightDp = 891,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Compact bar (200% font scale)",
    widthDp = 411,
    heightDp = 891,
    fontScale = 2f,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Medium bar",
    widthDp = 891,
    heightDp = 411,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Navigation rail",
    widthDp = 840,
    heightDp = 900,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun SAppPreview() {
    SApp()
}
