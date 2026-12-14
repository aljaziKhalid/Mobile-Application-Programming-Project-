package com.mystiq.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

private const val MAX_COLLAGE_IMAGES = 4

/**
 * Shows an outfit as a small collage of its clothing pictures (up to 4).
 *
 *  1 item  -> one big picture
 *  2 items -> stacked top / bottom
 *  3 items -> one wide picture on top, two below
 *  4 items -> 2 x 2 grid
 *
 * If the outfit has more than 4 items, a "+N" badge is shown in the corner.
 * Pass [totalCount] = the outfit's real item count so the badge is correct.
 */
@Composable
fun OutfitCollage(
    imageUris: List<String?>,
    modifier: Modifier = Modifier,
    totalCount: Int = imageUris.size,
    gap: Dp = 2.dp
) {
    val colors = MaterialTheme.colorScheme
    val shown = imageUris.take(MAX_COLLAGE_IMAGES)

    Box(modifier = modifier.background(colors.tertiaryContainer)) {

        if (shown.isEmpty()) {

            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = colors.onTertiaryContainer,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )

        } else {

            val rows = when (shown.size) {
                1 -> listOf(listOf(0))
                2 -> listOf(listOf(0), listOf(1))
                3 -> listOf(listOf(0), listOf(1, 2))
                else -> listOf(listOf(0, 1), listOf(2, 3))
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                rows.forEach { indices ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        indices.forEach { index ->
                            CollageCell(
                                imageUri = shown[index],
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }

            val extra = totalCount - shown.size

            if (extra > 0) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "+$extra",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = 6.dp,
                            vertical = 2.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CollageCell(
    imageUri: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant
        ),
        contentAlignment = Alignment.Center
    ) {

        if (!imageUri.isNullOrBlank()) {

            SubcomposeAsyncImage(
                model = imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { CellPlaceholder() },
                error = { CellPlaceholder() }
            )

        } else {

            CellPlaceholder()
        }
    }
}

@Composable
private fun CellPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Checkroom,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp)
        )
    }
}