package com.amahmouddm.scene.feature.discover.impl

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun DiscoverRoute(
    onMovieClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Use the preview catalogue until Discover has a live data source.
    DiscoverScreen(
        state = sampleDiscoverState,
        onAction = { action ->
            if (action is DiscoverAction.OpenMovie) {
                onMovieClick(action.id)
            } else {
                Toast.makeText(
                    context,
                    R.string.feature_discover_impl_sample_notice,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        },
        modifier = modifier,
    )
}
