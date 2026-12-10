package com.mystiq.ui.screens.archive

import androidx.annotation.StringRes

data class ArchivedOutfit(
    val id: Int,
    val name: String,
    val date: String = "",
    val category: String? = null,
    val categoryNames: List<String> = emptyList()
) {
    val allCategories: List<String>
        get() = (listOfNotNull(category) + categoryNames)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
}

data class ArchiveUIState(
    val archivedOutfits: List<ArchivedOutfit> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val pendingDeleteId: Int? = null,
    val isDeleting: Boolean = false,
    @param:StringRes val feedbackMessageRes: Int? = null
) {

    val categories: List<String>
        get() = archivedOutfits
            .flatMap { it.allCategories }
            .distinct()
            .sorted()

    val activeCategory: String?
        get() = selectedCategory?.takeIf {
            it in categories
        }

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
                activeCategory != null

    val pendingDeleteOutfit: ArchivedOutfit?
        get() = archivedOutfits.firstOrNull {
            it.id == pendingDeleteId
        }

    val filteredOutfits: List<ArchivedOutfit>
        get() {
            val query = searchQuery.trim()
            val category = activeCategory

            return archivedOutfits.filter { outfit ->

                val matchesCategory =
                    category == null ||
                            category in outfit.allCategories

                val matchesQuery =
                    query.isEmpty() ||
                            outfit.name.contains(
                                query,
                                ignoreCase = true
                            ) ||
                            outfit.date.contains(
                                query,
                                ignoreCase = true
                            ) ||
                            outfit.allCategories.any {
                                it.contains(
                                    query,
                                    ignoreCase = true
                                )
                            }

                matchesCategory && matchesQuery
            }
        }
}