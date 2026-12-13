
package com.mystiq.ui.screens.closet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.WearLogDao

class ClosetViewModelFactory(
    private val clothingItemDao: ClothingItemDao,
    private val wearLogDao: WearLogDao,
    private val userId: Long
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClosetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClosetViewModel(
                clothingItemDao,
                wearLogDao,
                userId
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
