package com.amahmouddm.scene.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

fun interface EntryBuilder {
    fun build(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    )
}
