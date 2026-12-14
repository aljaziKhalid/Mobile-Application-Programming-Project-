package com.example.mystic.outfit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mystiq.ui.components.OutfitCollage
import com.mystiq.ui.theme.Mystiq_FinalTheme

// Stateless layout: renders OutfitUiState and reports events upward.
@Composable
fun OutfitScreen(
    uiState: OutfitUiState,
    onBackClick: () -> Unit,
    onOutfitClick: (Outfit) -> Unit,
    onSelectAllClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val error = uiState.errorMessage

    // Screen background = Mystiq background (DustyMauve), content color = onBackground (SoftPink)
    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(Modifier.safeDrawingPadding().padding(16.dp)) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            // Panel (Cream, with DeepPlum content)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Your Outfits", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            uiState.isLoading -> {
                                CircularProgressIndicator()
                            }

                            error != null -> {
                                ErrorState(message = error, onRetryClick = onRetryClick)
                            }

                            uiState.outfits.isEmpty() -> {
                                EmptyOutfitsState()
                            }

                            else -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(uiState.outfits, key = { it.id }) { outfit ->
                                        OutfitCard(
                                            outfit = outfit,
                                            selected = outfit.id in uiState.selectedIds,
                                            onClick = { onOutfitClick(outfit) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Uses the theme's default button colors (primary / onPrimary)
                        Button(
                            onClick = onSelectAllClick,
                            enabled = uiState.outfits.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Select All") }

                        Spacer(Modifier.weight(1f))

                        FilledIconButton(onClick = onCloseClick) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }
            }
        }
    }
}

/** One saved outfit: a collage of its clothing pictures, tinted + ticked when selected. */
@Composable
private fun OutfitCard(
    outfit: Outfit,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        Modifier
            .aspectRatio(0.65f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        OutfitCollage(
            imageUris = outfit.items.map { it.imageUri },
            totalCount = outfit.items.size,
            modifier = Modifier.fillMaxSize()
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.primary.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = colors.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyOutfitsState() {
    val colors = MaterialTheme.colorScheme

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Icon(
            Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(56.dp)
        )

        Text(
            "No saved outfits yet",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            "Open your Closet, drag items onto the body preview, and tap Save outfit.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetryClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(message, textAlign = TextAlign.Center)

        TextButton(onClick = onRetryClick) {
            Text("Try again")
        }
    }
}

private val previewOutfits = listOf(
    Outfit(1, listOf(OutfitItemPreview(1, "White shirt"), OutfitItemPreview(2, "Blue jeans"))),
    Outfit(2, listOf(OutfitItemPreview(3, "Black boots"), OutfitItemPreview(2, "Blue jeans"))),
    Outfit(
        3,
        listOf(
            OutfitItemPreview(1, "White shirt"), OutfitItemPreview(2, "Blue jeans"),
            OutfitItemPreview(3, "Black boots")
        )
    ),
    Outfit(4, emptyList())
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OutfitScreenPreview() {
    Mystiq_FinalTheme {
        OutfitScreen(
            uiState = OutfitUiState(
                isLoading = false,
                outfits = previewOutfits,
                selectedIds = setOf(2)
            ),
            onBackClick = {}, onOutfitClick = {},
            onSelectAllClick = {}, onCloseClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OutfitScreenEmptyPreview() {
    Mystiq_FinalTheme {
        OutfitScreen(
            uiState = OutfitUiState(isLoading = false),
            onBackClick = {}, onOutfitClick = {},
            onSelectAllClick = {}, onCloseClick = {}
        )
    }
}