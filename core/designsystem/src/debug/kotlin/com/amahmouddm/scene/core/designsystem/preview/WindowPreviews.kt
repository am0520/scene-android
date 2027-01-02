package com.amahmouddm.scene.core.designsystem.preview

import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview

private const val COMPACT_WIDTH_DP = 411
private const val COMPACT_HEIGHT_DP = 891
private const val WIDE_WIDTH_DP = 840
private const val WIDE_HEIGHT_DP = 900
private const val LARGE_FONT_SCALE = 2f

@Target(AnnotationTarget.FUNCTION)
@Preview(
    name = "Compact",
    widthDp = COMPACT_WIDTH_DP,
    heightDp = COMPACT_HEIGHT_DP,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
annotation class CompactPreview

@Target(AnnotationTarget.FUNCTION)
@Preview(
    name = "Compact (200% font scale)",
    widthDp = COMPACT_WIDTH_DP,
    heightDp = COMPACT_HEIGHT_DP,
    fontScale = LARGE_FONT_SCALE,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
annotation class CompactLargeFontPreview

@Target(AnnotationTarget.FUNCTION)
@Preview(
    name = "Landscape",
    widthDp = COMPACT_HEIGHT_DP,
    heightDp = COMPACT_WIDTH_DP,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
annotation class LandscapePreview

@Target(AnnotationTarget.FUNCTION)
@Preview(
    name = "Wide",
    widthDp = WIDE_WIDTH_DP,
    heightDp = WIDE_HEIGHT_DP,
)
annotation class WidePreview

@Target(AnnotationTarget.FUNCTION)
@Preview(
    name = "Wide (dark)",
    widthDp = WIDE_WIDTH_DP,
    heightDp = WIDE_HEIGHT_DP,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
annotation class WideDarkPreview
