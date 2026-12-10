package com.mystiq.data.repository

import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.dao.HomeClothingRow
import kotlinx.coroutines.flow.Flow

class HomeRepository(
    private val clothingItemDao: ClothingItemDao
) {

    fun observeClothing(
        userId: Long
    ): Flow<List<HomeClothingRow>> {
        return clothingItemDao.observeHomeClothing(userId)
    }
}