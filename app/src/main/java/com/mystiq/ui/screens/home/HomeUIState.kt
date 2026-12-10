package com.mystiq.ui.screens.home

data class HomeClothingPreview(
    val id: Int,
    val name: String,
    val category: String? = null,
    val imageUri: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val recentOutfits: List<String> = emptyList(),
    val errorMessage: String? = null,
    val clothingCount: Int? = null,
    val outfitCount: Int? = null,
    val archivedCount: Int? = null,
    val recentItems: List<HomeClothingPreview> = emptyList()
)