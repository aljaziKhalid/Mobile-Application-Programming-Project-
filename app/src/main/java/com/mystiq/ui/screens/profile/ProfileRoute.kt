
package com.mystiq.ui.screens.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.flowOf

import com.mystiq.data.local.dao.UserDao
import com.mystiq.data.local.dao.ClothingItemDao

@Composable
fun ProfileRoute(
    currentUserId: Long?,
    userDao: UserDao,
    clothingItemDao: ClothingItemDao,
    onLogoutClick: () -> Unit,
    onClosetClick: () -> Unit,
    onBodyShapeClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onPreferencesClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onOutfitsClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    profileViewModel: ProfileViewModel = viewModel()
) {
    val userFlow = remember(currentUserId, userDao) {
        currentUserId?.let { userDao.observeUserById(it) }
            ?: flowOf(null)
    }

    val countFlow = remember(currentUserId, clothingItemDao) {
        currentUserId?.let {
            clothingItemDao.observeActiveItemCountForUser(it)
        } ?: flowOf(0)
    }

    val user by userFlow.collectAsState(initial = null)
    val closetCount by countFlow.collectAsState(initial = 0)

    val profileUiState by profileViewModel.uiState.collectAsState()

    val uiState = profileUiState.copy(
        username = user?.username ?: "User name",
        email = user?.email ?: "user@example.com",
        closetItemsCount = closetCount
    )

    ProfileScreen(
        uiState = uiState,
        onEditProfileClick = onEditProfileClick,
        onBodyShapeClick = onBodyShapeClick,
        onSettingsClick = onSettingsClick,
        onPreferencesClick = onPreferencesClick,
        onLogoutClick = onLogoutClick,
        onClosetClick = onClosetClick,
        onHomeClick = onHomeClick,
        onAddClick = onAddClick,
        onOutfitsClick = onOutfitsClick,
        onWishlistClick = onWishlistClick
    )
}
