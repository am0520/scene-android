package com.amahmouddm.scene.feature.discover.impl

import androidx.annotation.StringRes
import com.amahmouddm.scene.core.model.MovieCategory

@StringRes
internal fun MovieCategory.titleResource(): Int = when (this) {
    MovieCategory.TRENDING_THIS_WEEK -> R.string.feature_discover_impl_trending
    MovieCategory.NOW_PLAYING -> R.string.feature_discover_impl_now_playing
    MovieCategory.TOP_RATED -> R.string.feature_discover_impl_top_rated
}
