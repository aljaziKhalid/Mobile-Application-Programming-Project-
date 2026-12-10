package com.mystiq.ui.screens.archive

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.OutfitRepository

@Composable
fun ArchiveRoute(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = onBackClick,
    onClosetClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onOutfitsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onEditOutfitClick: ((Int) -> Unit)? = null
) {
    val context = LocalContext.current.applicationContext

    val repository = remember(context) {
        OutfitRepository(
            DatabaseProvider
                .getDatabase(context)
                .outfitDao()
        )
    }

    val factory = remember(repository, context) {
        ArchiveViewModelFactory(
            repository = repository,
            context = context
        )
    }

    val archiveViewModel: ArchiveViewModel = viewModel(
        factory = factory
    )

    val uiState by archiveViewModel.uiState

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(uiState.feedbackMessageRes) {
        uiState.feedbackMessageRes?.let { messageRes ->
            snackbarHostState.showSnackbar(
                message = context.getString(messageRes)
            )

            archiveViewModel.clearFeedback()
        }
    }

    ArchiveScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onDeleteClick = archiveViewModel::requestDelete,
        onConfirmDelete = archiveViewModel::confirmDelete,
        onDismissDelete = archiveViewModel::dismissDelete,
        onSearchQueryChange =
            archiveViewModel::onSearchQueryChange,
        onCategorySelected =
            archiveViewModel::onCategorySelected,
        onClearFilters = archiveViewModel::clearFilters,
        onRetryClick = archiveViewModel::loadArchive,
        onEditOutfitClick = onEditOutfitClick,
        onHomeClick = onHomeClick,
        onClosetClick = onClosetClick,
        onAddClick = onAddClick,
        onOutfitsClick = onOutfitsClick,
        onProfileClick = onProfileClick
    )
}