package com.mystiq.ui.screens.closet

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.local.dao.WearLogDao

@Composable
fun ClosetRoute(
    clothingItemDao: ClothingItemDao,
    wearLogDao: WearLogDao,
    userId: Long,
    onBackClick: () -> Unit,
    onAddItemClick: () -> Unit,
    onStatsClick: () -> Unit,
    onWearTrackerClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOutfitsClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    // Defaults to the app database, so MainActivity / MystiqNavHost don't need to change.
    outfitDao: OutfitDao = DatabaseProvider
        .getDatabase(LocalContext.current.applicationContext)
        .outfitDao()
) {
    val factory = remember(clothingItemDao, wearLogDao, outfitDao, userId) {
        ClosetViewModelFactory(
            clothingItemDao,
            wearLogDao,
            outfitDao,
            userId
        )
    }

    val closetViewModel: ClosetViewModel = viewModel(
        key = "closet_$userId",
        factory = factory
    )

    val uiState by closetViewModel.uiState.collectAsState()

    BackHandler(onBack = onBackClick)

    ClosetScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchQueryChange = closetViewModel::onSearchQueryChange,
        onRetryClick = closetViewModel::loadItems,
        onAddItemClick = onAddItemClick,
        onStatsClick = onStatsClick,
        onWearTrackerClick = onWearTrackerClick,
        onCategoriesClick = onCategoriesClick,
        onItemClick = onItemClick,

        // Connect Mark as Worn to Room database..
        onMarkWornClick = closetViewModel::markItemAsWorn,

        onHomeClick = onHomeClick,
        onOutfitsClick = onOutfitsClick,
        onProfileClick = onProfileClick,
        onWishlistClick = onWishlistClick,

        // Outfit builder (drag & drop)
        onAddToOutfit = closetViewModel::addToOutfit,
        onRemoveFromOutfit = closetViewModel::removeFromOutfit,
        onClearOutfit = closetViewModel::clearOutfit,
        onSaveOutfit = closetViewModel::saveOutfit,
        onSnackbarShown = closetViewModel::onSnackbarShown
    )
}