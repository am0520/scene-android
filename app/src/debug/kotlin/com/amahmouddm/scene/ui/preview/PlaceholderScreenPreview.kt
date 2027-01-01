package com.amahmouddm.scene.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import com.amahmouddm.scene.R
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.feature.discover.api.R as DiscoverR
import com.amahmouddm.scene.ui.PlaceholderDetailsScreen
import com.amahmouddm.scene.ui.PlaceholderScreen

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderScreenPreview() {
    AppTheme {
        PlaceholderScreen(
            title = stringResource(R.string.favourites),
            onItemClick = {},
        )
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderDetailsScreenPreview() {
    AppTheme {
        PlaceholderDetailsScreen(
            id = 1,
            source = stringResource(DiscoverR.string.feature_discover_api_title),
            onBack = {},
        )
    }
}
