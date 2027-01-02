package com.amahmouddm.scene.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.model.Movie

const val POSTER_RATIO = 2f / 3f

@Composable
fun MovieItem(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.core_ui_movie_detail_spacing),
        ),
    ) {
        Poster(
            url = movie.posterUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(POSTER_RATIO),
        )

        Text(
            text = movie.title?.takeIf { it.isNotBlank() }
                ?: movie.originalTitle?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.core_ui_untitled),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        movie.year?.let { year ->
            Text(
                text = year,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MovieItemLoading(
    progress: State<Float>,
    modifier: Modifier = Modifier,
) {
    ShimmerPlaceholder(
        progress = progress,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(POSTER_RATIO),
    )
}

@Composable
private fun Poster(
    url: String?,
    modifier: Modifier = Modifier,
) {
    val icon = painterResource(DesignSystemR.drawable.core_designsystem_film)
    val background = MaterialTheme.colorScheme.surfaceContainerHigh
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    val iconSize = dimensionResource(DesignSystemR.dimen.core_designsystem_film_icon_size)
    val fallback = remember(icon, background, tint, iconSize) {
        CenteredIconPainter(
            icon = icon,
            background = background,
            tint = tint,
            iconSize = iconSize,
        )
    }

    AsyncImage(
        model = url?.takeIf { it.isNotBlank() },
        contentDescription = null,
        placeholder = fallback,
        error = fallback,
        fallback = fallback,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(background),
    )
}

private class CenteredIconPainter(
    private val icon: Painter,
    private val background: Color,
    private val tint: Color,
    private val iconSize: Dp,
) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(background)

        val iconWidth = iconSize.toPx().coerceAtMost(size.minDimension)
        val left = (size.width - iconWidth) / 2
        val top = (size.height - iconWidth) / 2
        translate(left = left, top = top) {
            with(icon) {
                draw(
                    size = Size(iconWidth, iconWidth),
                    colorFilter = ColorFilter.tint(tint),
                )
            }
        }
    }
}
