package com.amahmouddm.scene.core.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource

/**
 * A null [failureKey] means no refresh failure. A changed key restarts the snackbar effect.
 */
@Composable
fun rememberRefreshSnackbarHostState(
    isRefreshing: Boolean,
    failureKey: Any?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
): SnackbarHostState {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnRetry by rememberUpdatedState(onRetry)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val message = stringResource(R.string.core_ui_refresh_error)
    val retryLabel = stringResource(R.string.core_ui_retry)

    LaunchedEffect(isRefreshing, failureKey, message, retryLabel) {
        if (!isRefreshing && failureKey != null) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = retryLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                currentOnRetry()
            } else {
                currentOnDismiss()
            }
        }
    }

    return snackbarHostState
}
