package com.amahmouddm.scene.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

typealias EntryBuilder = EntryProviderScope<NavKey>.(navigator: Navigator) -> Unit
