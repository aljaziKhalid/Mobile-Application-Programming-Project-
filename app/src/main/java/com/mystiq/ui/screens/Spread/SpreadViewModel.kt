
package com.mystiq.ui.screens.Spread

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.repository.SpreadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SpreadViewModel(
    private val repository: SpreadRepository,
    private val userId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpreadUiState())
    val uiState: StateFlow<SpreadUiState> =
        _uiState.asStateFlow()

    init {
        loadSpreadData()
    }

    private fun loadSpreadData() {
        viewModelScope.launch {
            repository.observeSpreadData(userId).collect { data ->

                val totalItems = data.categories.sumOf {
                    it.itemCount
                }

                fun getPercentage(vararg names: String): Int {
                    val count = data.categories
                        .filter { category ->
                            names.any {
                                category.categoryName.trim()
                                    .equals(it, ignoreCase = true)
                            }
                        }
                        .sumOf { it.itemCount }

                    return if (totalItems > 0) {
                        count * 100 / totalItems
                    } else {
                        0
                    }
                }

                val dominantColor = data.colors.maxByOrNull {
                    it.itemCount
                }

                val colorTotal = data.colors.sumOf {
                    it.itemCount
                }

                val colorPercentage =
                    if (colorTotal > 0 && dominantColor != null) {
                        dominantColor.itemCount * 100 / colorTotal
                    } else {
                        0
                    }

                _uiState.value = SpreadUiState(
                    shoesPercentage = getPercentage("Shoes", "Shoe"),
                    shirtsPercentage = getPercentage(
                        "Shirts", "Shirt", "Tops", "Top"
                    ),
                    jeansPercentage = getPercentage(
                        "Jeans", "Jean", "Pants", "Trousers"
                    ),
                    hatsPercentage = getPercentage(
                        "Hats", "Hat", "Caps", "Cap"
                    ),
                    dominantColorPercentage = colorPercentage,
                    dominantColorName =
                        dominantColor?.color ?: "No color yet",
                    isLoading = false
                )
            }
        }
    }
}
