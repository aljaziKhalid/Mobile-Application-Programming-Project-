
package com.mystiq.ui.screens.profile

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val closetItemsCount: Int = 0,
    val bodyShape: String = "",
    val isLoading: Boolean = true
)
