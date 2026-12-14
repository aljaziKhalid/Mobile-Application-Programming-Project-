package com.example.mystic.outfit

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.DatabaseProvider

// Same signature as before, so the NavHost call doesn't need to change.
@Composable
fun OutfitRoute(
    onBackClick: () -> Unit = {},
    viewModel: OutfitViewModel = viewModel(factory = rememberOutfitViewModelFactory())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // System back button also returns to the previous screen
    BackHandler(onBack = onBackClick)

    OutfitScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onOutfitClick = viewModel::onOutfitClick,
        onSelectAllClick = viewModel::onSelectAllClick,
        onCloseClick = viewModel::onCloseClick,
        onRetryClick = viewModel::loadOutfits
    )
}

@Composable
private fun rememberOutfitViewModelFactory(): ViewModelProvider.Factory {
    val context = LocalContext.current.applicationContext

    return remember(context) {
        val database = DatabaseProvider.getDatabase(context)
        OutfitViewModelFactory(
            outfitDao = database.outfitDao(),
            clothingItemDao = database.clothingItemDao()
        )
    }
}