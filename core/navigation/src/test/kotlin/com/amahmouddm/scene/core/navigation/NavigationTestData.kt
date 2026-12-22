package com.amahmouddm.scene.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object HomeNavKey : NavKey

@Serializable
internal data object FavouritesNavKey : NavKey

@Serializable
internal data object DetailsNavKey : NavKey
