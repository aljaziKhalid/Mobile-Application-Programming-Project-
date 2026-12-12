package com.mystiq.ui.screens.wishlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler

@Suppress("UNUSED_PARAMETER")
@Composable
fun WishlistRoute(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,          // kept for MainActivity; "Add to wishlist" now opens a dialog
    onItemClick: (Long) -> Unit,
    viewModel: WishlistViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onBackClick)

    WishlistScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAddClick = viewModel::onAddClick,
        onItemClick = onItemClick,
        onRemoveClick = viewModel::onRemoveClick,
        onAddDialogDismiss = viewModel::onAddDialogDismiss,
        onAddDialogSave = viewModel::onAddDialogSave
    )
}
