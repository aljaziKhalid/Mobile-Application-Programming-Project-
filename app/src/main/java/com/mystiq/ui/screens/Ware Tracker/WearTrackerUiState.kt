
package com.mystiq.ui.screens.WareTracker

data class WearItem(
    val id: Int,
    val name: String,
    val wearTimes: Int,
    val lastWorn: String,
    val isAlert: Boolean = false,
    val image: String = "",
    val lastWearLogId: Int? = null
)

data class WearTrackerUiState(
    val items: List<WearItem> = emptyList(),
    val message: String? = null
)
