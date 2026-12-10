package com.mystiq.ui.screens.archive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mystiq.R
import com.mystiq.ui.components.MystiqBottomBar

@Composable
fun ArchiveScreen(
    uiState: ArchiveUIState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onDeleteClick: (Int) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onCategorySelected: (String?) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onEditOutfitClick: ((Int) -> Unit)? = null,
    onHomeClick: () -> Unit = onBackClick,
    onClosetClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onOutfitsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    val showSearch =
        !uiState.isLoading &&
                uiState.errorMessage == null &&
                uiState.archivedOutfits.isNotEmpty()

    Scaffold(
        containerColor = colors.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "home",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->

        LazyVerticalGrid(
            columns = GridCells.Adaptive(
                minSize = 150.dp
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            item(span = { GridItemSpan(maxLineSpan) }) {
                ArchiveHeader(
                    count = uiState.archivedOutfits.size,
                    onBackClick = onBackClick
                )
            }

            if (showSearch) {

                item(
                    span = {
                        GridItemSpan(maxLineSpan)
                    }
                ) {
                    ArchiveSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange
                    )
                }

                if (uiState.hasActiveFilters) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.archive_clear_filters
                                )
                            )
                        }
                    }
                }

                if (uiState.categories.isNotEmpty()) {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        CategoryChips(
                            categories = uiState.categories,
                            selected = uiState.activeCategory,
                            onCategorySelected =
                                onCategorySelected
                        )
                    }
                }
            }

            when {

                uiState.isLoading -> {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        ArchiveLoadingState()
                    }
                }

                uiState.errorMessage != null -> {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        ArchiveErrorState(
                            message = uiState.errorMessage,
                            onRetryClick = onRetryClick
                        )
                    }
                }

                uiState.archivedOutfits.isEmpty() -> {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        ArchiveMessageState(
                            icon = Icons.Outlined.Inventory2,
                            title = stringResource(
                                R.string.archive_empty_title
                            ),
                            message = stringResource(
                                R.string.archive_empty_message
                            ),
                            actionLabel = stringResource(
                                R.string.archive_back_to_home
                            ),
                            onActionClick = onHomeClick
                        )
                    }
                }

                uiState.filteredOutfits.isEmpty() -> {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        ArchiveMessageState(
                            icon = Icons.Outlined.SearchOff,
                            title = stringResource(
                                R.string.archive_no_results_title
                            ),
                            message = stringResource(
                                R.string.archive_no_results_message
                            ),
                            actionLabel = stringResource(
                                R.string.archive_clear_filters
                            ),
                            onActionClick = onClearFilters
                        )
                    }
                }

                else -> {
                    items(
                        items = uiState.filteredOutfits,
                        key = { it.id }
                    ) { outfit ->

                        ArchiveCard(
                            outfit = outfit,
                            isDeleting = uiState.isDeleting,
                            onDeleteClick = {
                                onDeleteClick(outfit.id)
                            },
                            onEditClick =
                                onEditOutfitClick?.let { edit ->
                                    { edit(outfit.id) }
                                }
                        )
                    }
                }
            }
        }
    }

    uiState.pendingDeleteOutfit?.let { outfit ->

        AlertDialog(
            onDismissRequest = onDismissDelete,
            shape = RoundedCornerShape(20.dp),
            containerColor = colors.surfaceVariant,
            titleContentColor = colors.onSurfaceVariant,
            textContentColor = colors.onSurfaceVariant,
            icon = {
                Icon(
                    imageVector =
                        Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = colors.error
                )
            },
            title = {
                Text(
                    stringResource(
                        R.string.archive_delete_title
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.archive_delete_message,
                        outfit.name
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDelete,
                    enabled = !uiState.isDeleting
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(
                                R.string.archive_delete
                            ),
                            color = colors.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDelete,
                    enabled = !uiState.isDeleting
                ) {
                    Text(
                        stringResource(
                            R.string.archive_cancel
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun ArchiveHeader(
    count: Int,
    onBackClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Surface(
            onClick = onBackClick,
            shape = CircleShape,
            color = colors.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(
                        R.string.archive_back
                    ),
                    tint = colors.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(
                    R.string.archive_title
                ),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )

            Text(
                text = stringResource(
                    R.string.archive_subtitle
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground
            )
        }

        if (count > 0) {
            Surface(
                shape = CircleShape,
                color = colors.surfaceVariant
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 6.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun ArchiveSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        label = {
            Text(
                stringResource(
                    R.string.archive_search
                )
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(
                            R.string.archive_clear_search
                        )
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurfaceVariant,
            unfocusedTextColor = colors.onSurfaceVariant,
            focusedContainerColor = colors.surfaceVariant,
            unfocusedContainerColor = colors.surfaceVariant,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant
        )
    )
}

@Composable
private fun CategoryChips(
    categories: List<String>,
    selected: String?,
    onCategorySelected: (String?) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = colors.surfaceVariant,
        labelColor = colors.onSurfaceVariant,
        selectedContainerColor = colors.primary,
        selectedLabelColor = colors.onPrimary
    )

    LazyRow(
        horizontalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        item {
            FilterChip(
                selected = selected == null,
                onClick = {
                    onCategorySelected(null)
                },
                label = {
                    Text(
                        stringResource(
                            R.string.archive_all
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = chipColors,
                border = null
            )
        }

        items(
            items = categories,
            key = { it }
        ) { category ->

            FilterChip(
                selected = selected == category,
                onClick = {
                    onCategorySelected(category)
                },
                label = {
                    Text(category)
                },
                shape = RoundedCornerShape(12.dp),
                colors = chipColors,
                border = null
            )
        }
    }
}

@Composable
private fun ArchiveCard(
    outfit: ArchivedOutfit,
    isDeleting: Boolean,
    onDeleteClick: () -> Unit,
    onEditClick: (() -> Unit)?
) {
    val colors = MaterialTheme.colorScheme

    val editDescription = stringResource(
        R.string.archive_edit_description,
        outfit.name
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant
    ) {
        Column {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(colors.tertiaryContainer),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Outlined.Checkroom,
                    contentDescription = null,
                    tint = colors.onTertiaryContainer,
                    modifier = Modifier.size(40.dp)
                )

                if (outfit.allCategories.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceVariant
                    ) {
                        Text(
                            text = outfit.allCategories
                                .joinToString(", "),
                            style =
                                MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        top = 6.dp,
                        end = 4.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = outfit.name,
                        style =
                            MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant
                    )

                    if (outfit.date.isNotBlank()) {
                        Text(
                            text = outfit.date,
                            style =
                                MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    enabled = !isDeleting
                ) {
                    Icon(
                        imageVector =
                            Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(
                            R.string.archive_delete_description,
                            outfit.name
                        ),
                        tint = colors.onSurfaceVariant
                    )
                }
            }

            TextButton(
                onClick = {
                    onEditClick?.invoke()
                },
                enabled = onEditClick != null && !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
                    .semantics {
                        contentDescription = editDescription
                    }
            ) {
                Text(
                    text = stringResource(
                        R.string.archive_edit_outfit
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ArchiveLoadingState() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        CircularProgressIndicator()

        Text(
            text = stringResource(
                R.string.archive_loading
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ArchiveMessageState(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceVariant
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        colors.tertiaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onTertiaryContainer,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun ArchiveErrorState(
    message: String,
    onRetryClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(24.dp),
        color = colors.errorContainer
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = colors.onErrorContainer,
                modifier = Modifier.size(40.dp)
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onErrorContainer,
                textAlign = TextAlign.Center
            )

            OutlinedButton(
                onClick = onRetryClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.archive_retry
                    ),
                    color = colors.onErrorContainer
                )
            }
        }
    }
}