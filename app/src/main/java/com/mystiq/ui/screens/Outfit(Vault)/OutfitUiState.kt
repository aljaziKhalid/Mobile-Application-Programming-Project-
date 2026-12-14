package com.example.mystic.outfit

/** One clothing item inside a saved outfit (just what the screen needs to draw it). */
data class OutfitItemPreview(
    val id: Int,
    val name: String,
    val imageUri: String? = null
)

data class Outfit(
    val id: Int,
    val items: List<OutfitItemPreview>   // an outfit = several closet items saved together.
)

data class OutfitUiState(
    val isLoading: Boolean = true,
    val outfits: List<Outfit> = emptyList(),
    val selectedIds: Set<Int> = emptySet(),
    val errorMessage: String? = null
)