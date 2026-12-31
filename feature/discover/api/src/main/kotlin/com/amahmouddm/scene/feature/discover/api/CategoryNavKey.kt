package com.amahmouddm.scene.feature.discover.api

import androidx.navigation3.runtime.NavKey
import com.amahmouddm.scene.core.model.MovieCategory
import kotlinx.serialization.Serializable

@Serializable
data class CategoryNavKey(val category: MovieCategory) : NavKey
