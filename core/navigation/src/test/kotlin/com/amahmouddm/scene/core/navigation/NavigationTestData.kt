package com.amahmouddm.scene.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object FirstRoot : NavKey

@Serializable
internal data object SecondRoot : NavKey

@Serializable
internal data object Child : NavKey
