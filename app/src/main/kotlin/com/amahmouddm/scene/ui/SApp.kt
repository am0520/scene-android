package com.amahmouddm.scene.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import kotlinx.serialization.Serializable

@Composable
internal fun SApp(
    modifier: Modifier = Modifier,
) {
    AppTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = modifier
                .fillMaxSize()
        ) {
            val backStack = rememberNavBackStack(PlaceholderNavKey)

            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryProvider = entryProvider {
                    entry<PlaceholderNavKey> {
                        PlaceholderScreen()
                    }
                }
            )
        }
    }
}

@Serializable
private data object PlaceholderNavKey : NavKey

@Composable
private fun PlaceholderScreen(modifier: Modifier = Modifier) {
    Text(
        "scene",
        fontSize = 40.sp,
        modifier = modifier
            .fillMaxSize()
            .wrapContentSize()
    )
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun SAppPreview() {
    AppTheme {
        SApp()
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderScreenPreview() {
    AppTheme {
        PlaceholderScreen()
    }
}
