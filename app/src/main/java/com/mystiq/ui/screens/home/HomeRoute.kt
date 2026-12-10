package com.mystiq.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.HomeRepository

@Composable
fun HomeRoute(
    onClosetClick: () -> Unit,
    onVaultClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onCameraClick: () -> Unit,
    onProfileClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onAddClick: () -> Unit = onCameraClick,
    onOutfitsClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {}
) {
    val context = LocalContext.current.applicationContext

    val repository = remember(context) {
        HomeRepository(
            clothingItemDao = DatabaseProvider
                .getDatabase(context)
                .clothingItemDao()
        )
    }

    val factory = remember(repository, context) {
        HomeViewModelFactory(
            repository = repository,
            context = context
        )
    }

    val homeViewModel: HomeViewModel = viewModel(
        factory = factory
    )

    val uiState by homeViewModel.uiState
        .collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onClosetClick = onClosetClick,
        onVaultClick = onVaultClick,
        onArchiveClick = onArchiveClick,
        onCameraClick = onCameraClick,
        onProfileClick = onProfileClick,
        onHomeClick = onHomeClick,
        onAddClick = onAddClick,
        onOutfitsClick = onOutfitsClick,
        onRetryClick = homeViewModel::loadRecentOutfits,
        onWishlistClick = onWishlistClick
    )
}