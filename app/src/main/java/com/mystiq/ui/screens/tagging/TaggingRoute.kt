
package com.mystiq.ui.screens.tagging

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.ClothingItemRepository
import com.mystiq.ui.components.MystiqBottomBar

@Composable
fun TaggingRoute(
    imageUri: String?,
    userId: Long,
    onBackClick: () -> Unit,
    onAddItemClick: () -> Unit,
    onHomeClick: () -> Unit,
    onClosetClick: () -> Unit,
    onAddClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current

    val database = remember(context) {
        DatabaseProvider.getDatabase(context)
    }

    val repository = remember(database) {
        ClothingItemRepository(
            clothingItemDao = database.clothingItemDao(),
            categoryDao = database.categoryDao()
        )
    }

    val factory = remember(repository) {
        TaggingViewModelFactory(repository)
    }


    val viewModel: TaggingViewModel = viewModel(
        key = "tagging_${imageUri}",
        factory = factory
    )


    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    LaunchedEffect(imageUri) {
        viewModel.setImageUri(imageUri)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onAddItemClick()
        }
    }

    Scaffold(
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "add",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->

        TaggingScreen(
            uiState = uiState,
            onBackClick = onBackClick,
            onNameChange = viewModel::onNameChange,
            onCategoryChange = viewModel::onCategoryChange,
            onColorChange = viewModel::onColorChange,
            onBrandChange = viewModel::onBrandChange,
            onAddItemClick = {
                viewModel.saveItem(userId)
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
