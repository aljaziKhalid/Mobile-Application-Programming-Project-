package com.mystiq.data.repository

import com.mystiq.data.local.dao.DraftOutfitCategoryRow
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.local.entity.OutfitEntity
import kotlinx.coroutines.flow.Flow

class OutfitRepository(
    private val outfitDao: OutfitDao
) {

    companion object {
        private const val DRAFT = "DRAFT"
        private const val SAVED = "SAVED"
    }

    fun observeDraftOutfits(
        userId: Long
    ): Flow<List<OutfitEntity>> {
        return outfitDao.observeDraftOutfits(userId)
    }

    fun observeSavedOutfits(
        userId: Long
    ): Flow<List<OutfitEntity>> {
        return outfitDao.observeSavedOutfits(userId)
    }

    fun observeDraftCount(
        userId: Long
    ): Flow<Int> {
        return outfitDao.observeDraftCount(userId)
    }

    fun observeSavedCount(
        userId: Long
    ): Flow<Int> {
        return outfitDao.observeSavedCount(userId)
    }

    fun observeRecentOutfits(
        userId: Long,
        limit: Int = 5
    ): Flow<List<OutfitEntity>> {
        return outfitDao.observeRecentOutfits(
            userId = userId,
            limit = limit
        )
    }

    fun observeDraftCategories(
        userId: Long
    ): Flow<List<DraftOutfitCategoryRow>> {
        return outfitDao.observeDraftCategories(userId)
    }

    suspend fun getOutfitById(
        outfitId: Int,
        userId: Long
    ): OutfitEntity? {
        return outfitDao.getOutfitById(
            outfitId = outfitId,
            userId = userId
        )
    }

    suspend fun getOutfitClothingIds(
        outfitId: Int,
        userId: Long
    ): List<Int> {
        return outfitDao.getOutfitClothingIds(
            outfitId = outfitId,
            userId = userId
        )
    }

    suspend fun saveDraft(
        userId: Long,
        clothingItemIds: List<Int>,
        outfitId: Int = 0
    ): Long {
        return outfitDao.saveOutfit(
            outfit = OutfitEntity(
                outfitId = outfitId,
                status = DRAFT,
                userId = userId
            ),
            clothingItemIds = clothingItemIds
        )
    }

    suspend fun saveCompletedOutfit(
        userId: Long,
        clothingItemIds: List<Int>,
        outfitId: Int = 0
    ): Long {

        require(clothingItemIds.isNotEmpty())

        return outfitDao.saveOutfit(
            outfit = OutfitEntity(
                outfitId = outfitId,
                status = SAVED,
                userId = userId
            ),
            clothingItemIds = clothingItemIds
        )
    }

    suspend fun deleteDraft(
        outfitId: Int,
        userId: Long
    ): Boolean {
        return outfitDao.deleteDraftById(
            outfitId = outfitId,
            userId = userId
        ) > 0
    }

    suspend fun deleteSavedOutfit(
        outfitId: Int,
        userId: Long
    ): Boolean {
        return outfitDao.deleteSavedOutfit(
            outfitId = outfitId,
            userId = userId
        ) > 0
    }
}