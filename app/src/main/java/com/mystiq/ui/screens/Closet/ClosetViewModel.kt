package com.mystiq.ui.screens.closet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.local.dao.WearLogDao
import com.mystiq.data.local.entity.OutfitEntity
import com.mystiq.data.local.entity.WearLogEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClosetViewModel(
    private val clothingItemDao: ClothingItemDao,
    private val wearLogDao: WearLogDao,
    private val outfitDao: OutfitDao,
    private val userId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClosetUiState())
    val uiState: StateFlow<ClosetUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadItems()
    }

    fun loadItems() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                clothingItemDao.observeHomeClothing(userId).collect { rows ->

                    val items = rows.map { row ->
                        ClosetItemUi(
                            id = row.id.toLong(),
                            name = row.name,
                            category = row.category,
                            imageUri = row.imageUri
                        )
                    }
                    val itemsById = items.associateBy { it.id }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            items = items,
                            errorMessage = null,
                            // Keep the outfit in sync with the closet: refresh names/photos and
                            // drop anything that was archived or deleted in the meantime.
                            outfitItems = state.outfitItems.mapNotNull { itemsById[it.id] }
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Your closet couldn't be loaded."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun markItemAsWorn(itemId: Long) {
        viewModelScope.launch {
            try {
                val wearLog = WearLogEntity(
                    userId = userId,
                    clothingItemId = itemId.toInt(),
                    wornAtEpochMillis = System.currentTimeMillis()
                )

                wearLogDao.insertWearLog(wearLog)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Couldn't save the wear record."
                    )
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Outfit builder (drag & drop)
    // ---------------------------------------------------------------------------------------

    /** Called when the user drops a closet item onto the outfit drop zone. */
    fun addToOutfit(itemId: Long) {
        val state = _uiState.value
        val item = state.items.firstOrNull { it.id == itemId } ?: return

        when {
            state.outfitItems.any { it.id == itemId } ->
                showMessage("That item is already in your outfit")

            state.outfitItems.size >= MAX_OUTFIT_ITEMS ->
                showMessage("An outfit can have up to $MAX_OUTFIT_ITEMS items")

            else -> _uiState.update {
                it.copy(outfitItems = it.outfitItems + item)
            }
        }
    }

    fun removeFromOutfit(itemId: Long) {
        _uiState.update { state ->
            state.copy(outfitItems = state.outfitItems.filterNot { it.id == itemId })
        }
    }

    fun clearOutfit() {
        _uiState.update { it.copy(outfitItems = emptyList()) }
    }

    /** Saves the current drop-zone items as one outfit (status "SAVED"). */
    fun saveOutfit() {
        val state = _uiState.value

        if (state.isSavingOutfit) return

        if (state.outfitItems.size < MIN_OUTFIT_ITEMS) {
            showMessage("Add at least $MIN_OUTFIT_ITEMS items to save an outfit")
            return
        }

        _uiState.update { it.copy(isSavingOutfit = true) }

        viewModelScope.launch {
            try {
                outfitDao.saveOutfit(
                    outfit = OutfitEntity(
                        userId = userId,
                        status = "SAVED"
                    ),
                    clothingItemIds = state.outfitItems.map { it.id.toInt() }
                )

                _uiState.update {
                    it.copy(
                        outfitItems = emptyList(),
                        isSavingOutfit = false,
                        snackbarMessage = "Outfit saved"
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingOutfit = false,
                        snackbarMessage = "Couldn't save the outfit. Please try again."
                    )
                }
            }
        }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }
}

//.