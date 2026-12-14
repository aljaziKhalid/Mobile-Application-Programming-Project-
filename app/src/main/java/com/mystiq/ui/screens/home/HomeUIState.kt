package com.mystiq.ui.screens.home

data class HomeClothingPreview(
    val id: Int,
    val name: String,
    val category: String? = null,
    val imageUri: String? = null
)

/** A saved outfit as shown in "Recent fits": its name plus the pictures of its items. */
data class HomeOutfitPreview(
    val id: Int,
    val name: String,
    val imageUris: List<String?> = emptyList(),
    val itemCount: Int = imageUris.size
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val recentOutfits: List<HomeOutfitPreview> = emptyList(),
    val errorMessage: String? = null,
    val clothingCount: Int? = null,
    val outfitCount: Int? = null,
    val archivedCount: Int? = null,
    val recentItems: List<HomeClothingPreview> = emptyList()
)