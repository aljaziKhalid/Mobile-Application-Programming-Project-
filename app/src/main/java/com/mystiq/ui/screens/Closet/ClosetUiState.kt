package com.mystiq.ui.screens.closet

/** An outfit needs at least this many items before it can be saved. */
const val MIN_OUTFIT_ITEMS = 2

/** The outfit drop zone holds at most this many items. */
const val MAX_OUTFIT_ITEMS = 8

/** What the screen needs to draw one clothing item. */
data class ClosetItemUi(
    val id: Long,
    val name: String,
    val category: String,
    val imageUri: String? = null
)

/**
 * The closet has 4 UI states:
 *  1. Loading  -> isLoading = true
 *  2. Error    -> errorMessage != null
 *  3. Empty    -> items is empty  (the design in the wireframe)
 *  4. Content  -> items has data
 *
 * On top of that, the outfit builder keeps its own state:
 *  - outfitItems: the items the user has dragged into the outfit drop zone
 *  - isSavingOutfit: true while the outfit is being written to Room
 *  - snackbarMessage: a one-shot message ("Outfit saved", errors, ...)..
 */
data class ClosetUiState(
    val isLoading: Boolean = true,
    val items: List<ClosetItemUi> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val outfitItems: List<ClosetItemUi> = emptyList(),
    val isSavingOutfit: Boolean = false,
    val snackbarMessage: String? = null
) {
    val visibleItems: List<ClosetItemUi>
        get() = if (searchQuery.isBlank()) items else items.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true)
        }

    val canSaveOutfit: Boolean
        get() = outfitItems.size >= MIN_OUTFIT_ITEMS && !isSavingOutfit
}