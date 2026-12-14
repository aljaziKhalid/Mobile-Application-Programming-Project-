package com.example.mystic.outfit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OutfitViewModel(
    private val outfitDao: OutfitDao,
    private val clothingItemDao: ClothingItemDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(OutfitUiState())
    val uiState: StateFlow<OutfitUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadOutfits()
    }

    /**
     * Watches the logged-in user's SAVED outfits and their clothing pictures.
     * Updates automatically when an outfit is saved from the Closet screen.
     */
    fun loadOutfits() {
        loadJob?.cancel()

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        loadJob = viewModelScope.launch {

            SessionManager.userId.collectLatest { userId ->

                if (userId == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            outfits = emptyList(),
                            selectedIds = emptySet(),
                            errorMessage = "Please sign in to see your outfits."
                        )
                    }
                    return@collectLatest
                }

                try {
                    combine(
                        outfitDao.observeSavedOutfits(userId),
                        clothingItemDao.observeHomeClothing(userId)
                    ) { savedOutfits, clothing ->

                        val clothingById = clothing.associateBy { it.id }

                        savedOutfits.map { outfit ->

                            val itemIds = outfitDao.getOutfitClothingIds(
                                outfitId = outfit.outfitId,
                                userId = userId
                            )

                            Outfit(
                                id = outfit.outfitId,
                                items = itemIds.mapNotNull { id ->
                                    clothingById[id]?.let { row ->
                                        OutfitItemPreview(
                                            id = row.id,
                                            name = row.name,
                                            imageUri = row.imageUri
                                        )
                                    }
                                }
                            )
                        }

                    }.collect { outfits ->

                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                outfits = outfits,
                                errorMessage = null,
                                // drop selections for outfits that no longer exist
                                selectedIds = state.selectedIds
                                    .intersect(outfits.map { it.id }.toSet())
                            )
                        }
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Your outfits couldn't be loaded."
                        )
                    }
                }
            }
        }
    }

    fun onOutfitClick(outfit: Outfit) {
        _uiState.update { state ->
            val newSelection =
                if (outfit.id in state.selectedIds) state.selectedIds - outfit.id
                else state.selectedIds + outfit.id
            state.copy(selectedIds = newSelection)
        }
    }

    fun onSelectAllClick() {
        _uiState.update { state -> state.copy(selectedIds = state.outfits.map { it.id }.toSet()) }
    }

    // X button – TODO confirm (clear selection vs delete)
    fun onCloseClick() {
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }
}

class OutfitViewModelFactory(
    private val outfitDao: OutfitDao,
    private val clothingItemDao: ClothingItemDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(OutfitViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return OutfitViewModel(outfitDao, clothingItemDao) as T
    }
}