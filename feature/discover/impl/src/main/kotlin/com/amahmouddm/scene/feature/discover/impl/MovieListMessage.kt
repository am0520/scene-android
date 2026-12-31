package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR

@Composable
internal fun MovieListMessage(
    text: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPadding = dimensionResource(
        DesignSystemR.dimen.core_designsystem_layout_horizontal_margin,
    ) + dimensionResource(R.dimen.feature_discover_impl_message_extra_horizontal_padding)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = horizontalPadding,
                vertical = dimensionResource(
                    R.dimen.feature_discover_impl_message_vertical_padding,
                ),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_message_spacing),
            Alignment.CenterVertically,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )

        Button(onClick = onClick) {
            Text(action)
        }
    }
}
