package com.amahmouddm.scene.core.ui.preview

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.sample.sampleMovies
import com.amahmouddm.scene.core.ui.MovieItem
import com.amahmouddm.scene.core.ui.MovieItemLoading
import com.amahmouddm.scene.core.ui.R

@Preview
@Composable
private fun MovieItemPreview() {
    AppTheme {
        Surface {
            MovieItem(
                movie = sampleMovies[1],
                onClick = {},
                modifier = Modifier.width(dimensionResource(R.dimen.core_ui_movie_width)),
            )
        }
    }
}

@Preview
@Composable
private fun MovieItemLoadingPreview() {
    AppTheme {
        Surface {
            MovieItemLoading(
                progress = remember { mutableFloatStateOf(0.5f) },
                modifier = Modifier.width(dimensionResource(R.dimen.core_ui_movie_width)),
            )
        }
    }
}
