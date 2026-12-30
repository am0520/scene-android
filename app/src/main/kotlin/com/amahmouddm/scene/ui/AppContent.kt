package com.amahmouddm.scene.ui

import androidx.compose.runtime.Composable

internal interface AppContent {
    @Composable
    fun Content()
}

internal object DefaultAppContent : AppContent {
    @Composable
    override fun Content() {
        SApp()
    }
}
