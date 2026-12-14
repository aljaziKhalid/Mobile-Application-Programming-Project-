package com.mystiq.ui.screens.closet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.local.dao.WearLogDao

class ClosetViewModelFactory(
    private val clothingItemDao: ClothingItemDao,
    private val wearLogDao: WearLogDao,
    private val outfitDao: OutfitDao,
    private val userId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ClosetViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }

        return ClosetViewModel(
            clothingItemDao = clothingItemDao,
            wearLogDao = wearLogDao,
            outfitDao = outfitDao,
            userId = userId
        ) as T
    }
}
//.