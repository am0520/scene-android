package com.amahmouddm.scene.core.navigation

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.*
import androidx.navigation3.runtime.serialization.NavKeySerializer

class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    var topLevelRoute: NavKey by topLevelRoute
    val currentRoute: NavKey
        get() = backStacks.getValue(topLevelRoute).last()

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>
    ): List<NavEntry<NavKey>> {

        val decoratedEntries = backStacks.mapValues { (_, stack) ->

            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>()
            )

            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }

        val currentEntries =
            decoratedEntries.getValue(topLevelRoute)

        return if (topLevelRoute == startRoute) {
            currentEntries
        } else {
            decoratedEntries.getValue(startRoute) +
                currentEntries
        }
    }
}

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: Set<NavKey>
): NavigationState {

    require(startRoute in topLevelRoutes)

    val topLevelRoute = rememberNavKey(startRoute)

    val backStacks = topLevelRoutes.associateWith { route ->
        key(route) {
            rememberNavBackStack(route)
        }
    }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks
        )
    }
}

@Composable
private fun rememberNavKey(
    initialKey: NavKey
): MutableState<NavKey> {
    return rememberSerializable(
        stateSerializer = NavKeySerializer()
    ) {
        mutableStateOf(initialKey)
    }
}
