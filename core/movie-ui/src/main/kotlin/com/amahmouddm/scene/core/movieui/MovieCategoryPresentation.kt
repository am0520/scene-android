package com.amahmouddm.scene.core.movieui

import androidx.annotation.StringRes
import com.amahmouddm.scene.core.model.MovieCategory

@StringRes
fun MovieCategory.titleResource(): Int = when (this) {
    MovieCategory.TRENDING_THIS_WEEK -> R.string.core_movie_ui_trending
    MovieCategory.NOW_PLAYING -> R.string.core_movie_ui_now_playing
    MovieCategory.TOP_RATED -> R.string.core_movie_ui_top_rated
}
