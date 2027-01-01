package com.amahmouddm.scene.core.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.amahmouddm.scene.core.designsystem.preview.CompactLargeFontPreview
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.ui.MovieListMessage
import com.amahmouddm.scene.core.ui.R

@CompactPreview
@CompactLargeFontPreview
@Composable
private fun MovieListMessagePreview() {
    AppTheme {
        Surface {
            MovieListMessage(
                text = stringResource(R.string.core_ui_offline),
                action = stringResource(R.string.core_ui_retry),
                onClick = {},
            )
        }
    }
}
