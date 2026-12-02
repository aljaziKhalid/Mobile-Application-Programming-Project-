
package com.mystiq.data.repository

import com.mystiq.data.local.dao.CategoryDao
import com.mystiq.data.local.dao.ClothingItemDao
import com.mystiq.data.local.entity.CategoryEntity
import com.mystiq.data.local.entity.ClothingItemEntity
import kotlinx.coroutines.flow.first

class ClothingItemRepository(
    private val clothingItemDao: ClothingItemDao,
    private val categoryDao: CategoryDao
) {

    suspend fun addClothingItem(
        userId: Long,
        name: String,
        categoryName: String,
        color: String,
        brand: String,
        imageUri: String
    ): Long {

        val category = categoryDao
            .getCategoriesByUser(userId)
            .first()
            .firstOrNull {
                it.name.equals(categoryName.trim(), ignoreCase = true)
            }

        val categoryId = category?.categoryId
            ?: categoryDao.insertCategory(
                CategoryEntity(
                    userId = userId,
                    name = categoryName.trim()
                )
            ).toInt()

        return clothingItemDao.insertItem(
            ClothingItemEntity(
                name = name.trim(),
                categoryId = categoryId,
                color = color.trim(),
                brand = brand.trim(),
                imageUri = imageUri
            )
        )
    }
}
