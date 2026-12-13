
package com.mystiq.ui.screens.closet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.WearLogDao
import com.mystiq.data.local.entity.WearLogEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClosetViewModel(
    private val clothingItemDao: ClothingItemDao,
    private val wearLogDao: WearLogDao,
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

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = items,
                            errorMessage = null
                        )
                    }
                }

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
}
