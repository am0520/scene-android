package com.amahmouddm.scene.core.navigation

import androidx.navigation3.runtime.NavKey

class Navigator(
    private val state: NavigationState,
) {
    fun navigate(route: NavKey) {
        if (route in state.backStacks) {
            state.topLevelRoute = route
        } else {
            state.backStacks
                .getValue(state.topLevelRoute)
                .add(route)
        }
    }

    fun goBack() {
        val currentStack =
            state.backStacks.getValue(state.topLevelRoute)

        when {
            currentStack.size > 1 -> {
                currentStack.removeLastOrNull()
            }

            state.topLevelRoute != state.startRoute -> {
                state.topLevelRoute = state.startRoute
            }
        }
    }
}
