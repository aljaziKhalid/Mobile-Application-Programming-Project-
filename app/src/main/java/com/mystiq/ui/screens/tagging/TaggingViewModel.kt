
package com.mystiq.ui.screens.tagging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.repository.ClothingItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaggingViewModel(
    private val repository: ClothingItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaggingUiState())
    val uiState: StateFlow<TaggingUiState> = _uiState.asStateFlow()


    fun setImageUri(uri: String?) {
        _uiState.value = TaggingUiState(
            imageUri = uri
        )
    }


    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(name = value, errorMessage = null)
        }
    }

    fun onCategoryChange(value: String) {
        _uiState.update {
            it.copy(category = value, errorMessage = null)
        }
    }

    fun onColorChange(value: String) {
        _uiState.update {
            it.copy(color = value, errorMessage = null)
        }
    }

    fun onBrandChange(value: String) {
        _uiState.update {
            it.copy(brand = value, errorMessage = null)
        }
    }

    fun canAddItem(): Boolean {
        val state = _uiState.value

        if (state.name.isBlank() || state.category.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage =
                        "Please enter the item name and category."
                )
            }
            return false
        }

        if (state.imageUri.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Please select an image."
                )
            }
            return false
        }

        return true
    }

    fun saveItem(userId: Long) {
        if (_uiState.value.isSaving || !canAddItem()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null)
            }

            try {
                val state = _uiState.value

                repository.addClothingItem(
                    userId = userId,
                    name = state.name,
                    categoryName = state.category,
                    color = state.color,
                    brand = state.brand,
                    imageUri = state.imageUri!!
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSaved = true
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage =
                            "Failed to save item. Please try again."
                    )
                }
            }
        }
    }
}
