package com.mystiq.ui.screens.wishlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.local.entity.WishlistItemEntity
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reads and writes the wishlist_items table through WishlistDao.
 * The list updates by itself: Room's Flow emits again after every insert/delete.
 */
class WishlistViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DatabaseProvider.getDatabase(application)
    private val wishlistDao = database.wishlistDao()

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    private var userId: Long? = null

    init {
        loadWishlist()
    }

    private fun loadWishlist() {
        viewModelScope.launch {
            try {
                val id = SessionManager.currentUserIdOrDemo(database)
                userId = id
                wishlistDao.getWishlistItems(id).collect { entities ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            items = entities.map { it.toUi() },
                            errorMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Your wishlist couldn't be loaded.")
                }
            }
        }
    }

    /** "Add to wishlist" button */
    fun onAddClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onAddDialogDismiss() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    /** Save button in the dialog -> INSERT into wishlist_items */
    fun onAddDialogSave(name: String, category: String) {
        val id = userId ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            wishlistDao.insert(
                WishlistItemEntity(
                    userId = id,
                    name = name.trim(),
                    category = category.trim().ifBlank { null }
                )
            )
            _uiState.update { it.copy(showAddDialog = false) }
        }
    }

    /** Heart on a card -> DELETE from wishlist_items */
    fun onRemoveClick(itemId: Long) {
        viewModelScope.launch {
            wishlistDao.deleteById(itemId.toInt())
        }
    }
}

private fun WishlistItemEntity.toUi() = WishlistItemUi(
    id = wishlistId.toLong(),
    name = name,
    category = category.orEmpty(),
    imageUri = imageUri
)