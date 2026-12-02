
package com.mystiq.ui.screens.tagging

data class TaggingUiState(
    val imageUri: String? = null,
    val name: String = "",
    val category: String = "",
    val color: String = "",
    val brand: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
