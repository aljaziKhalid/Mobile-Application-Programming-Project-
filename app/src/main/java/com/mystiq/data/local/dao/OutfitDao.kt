package com.mystiq.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mystiq.data.local.entity.OutfitEntity
import com.mystiq.data.local.entity.OutfitItemEntity
import kotlinx.coroutines.flow.Flow

data class DraftOutfitCategoryRow(
    val outfitId: Int,
    val categoryName: String?
)

@Dao
abstract class OutfitDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertOutfit(
        outfit: OutfitEntity
    ): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertOutfitItems(
        items: List<OutfitItemEntity>
    )

    @Query("""
        UPDATE outfits
        SET status = :status
        WHERE outfitId = :outfitId
        AND userId = :userId
    """)
    protected abstract suspend fun updateOutfitStatus(
        outfitId: Int,
        userId: Long,
        status: String
    ): Int

    @Query("""
        DELETE FROM outfit_items
        WHERE outfitId = :outfitId
        AND outfitId IN (
            SELECT outfitId
            FROM outfits
            WHERE userId = :userId
        )
    """)
    protected abstract suspend fun clearOutfitItems(
        outfitId: Int,
        userId: Long
    )

    @Query("""
        SELECT * FROM outfits
        WHERE userId = :userId
        ORDER BY outfitId DESC
    """)
    abstract suspend fun getAllOutfits(
        userId: Long
    ): List<OutfitEntity>

    @Query("""
        SELECT * FROM outfits
        WHERE outfitId = :outfitId
        AND userId = :userId
        LIMIT 1
    """)
    abstract suspend fun getOutfitById(
        outfitId: Int,
        userId: Long
    ): OutfitEntity?

    @Query("""
        SELECT * FROM outfits
        WHERE status = 'DRAFT'
        AND userId = :userId
        ORDER BY outfitId DESC
    """)
    abstract fun observeDraftOutfits(
        userId: Long
    ): Flow<List<OutfitEntity>>

    @Query("""
        SELECT * FROM outfits
        WHERE status = 'SAVED'
        AND userId = :userId
        ORDER BY outfitId DESC
    """)
    abstract fun observeSavedOutfits(
        userId: Long
    ): Flow<List<OutfitEntity>>

    @Query("""
        SELECT COUNT(*) FROM outfits
        WHERE status = 'DRAFT'
        AND userId = :userId
    """)
    abstract fun observeDraftCount(
        userId: Long
    ): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM outfits
        WHERE status = 'SAVED'
        AND userId = :userId
    """)
    abstract fun observeSavedCount(
        userId: Long
    ): Flow<Int>

    @Query("""
        SELECT * FROM outfits
        WHERE status = 'SAVED'
        AND userId = :userId
        ORDER BY outfitId DESC
        LIMIT :limit
    """)
    abstract fun observeRecentOutfits(
        userId: Long,
        limit: Int
    ): Flow<List<OutfitEntity>>

    @Query("""
        SELECT DISTINCT
            o.outfitId AS outfitId,
            c.name AS categoryName
        FROM outfits AS o
        LEFT JOIN outfit_items AS oi
            ON o.outfitId = oi.outfitId
        LEFT JOIN clothing_items AS ci
            ON oi.clothingItemId = ci.id
        LEFT JOIN category AS c
            ON ci.categoryId = c.categoryId
            AND c.userId = :userId
        WHERE o.status = 'DRAFT'
        AND o.userId = :userId
        ORDER BY o.outfitId DESC, c.name ASC
    """)
    abstract fun observeDraftCategories(
        userId: Long
    ): Flow<List<DraftOutfitCategoryRow>>

    @Query("""
        SELECT oi.clothingItemId
        FROM outfit_items AS oi
        INNER JOIN outfits AS o
            ON oi.outfitId = o.outfitId
        INNER JOIN clothing_items AS ci
            ON oi.clothingItemId = ci.id
        INNER JOIN category AS c
            ON ci.categoryId = c.categoryId
        WHERE oi.outfitId = :outfitId
        AND o.userId = :userId
        AND c.userId = :userId
        ORDER BY oi.clothingItemId
    """)
    abstract suspend fun getOutfitClothingIds(
        outfitId: Int,
        userId: Long
    ): List<Int>

    @Query("""
        SELECT COUNT(*)
        FROM clothing_items AS ci
        INNER JOIN category AS c
            ON ci.categoryId = c.categoryId
        WHERE ci.id IN (:itemIds)
        AND c.userId = :userId
    """)
    protected abstract suspend fun countOwnedClothingItems(
        userId: Long,
        itemIds: List<Int>
    ): Int

    @Query("""
        DELETE FROM outfits
        WHERE outfitId = :outfitId
        AND userId = :userId
        AND status = 'DRAFT'
    """)
    abstract suspend fun deleteDraftById(
        outfitId: Int,
        userId: Long
    ): Int

    @Query("""
        DELETE FROM outfits
        WHERE outfitId = :outfitId
        AND userId = :userId
        AND status = 'SAVED'
    """)
    abstract suspend fun deleteSavedOutfit(
        outfitId: Int,
        userId: Long
    ): Int

    @Transaction
    open suspend fun saveOutfit(
        outfit: OutfitEntity,
        clothingItemIds: List<Int>
    ): Long {

        val userId = requireNotNull(outfit.userId) {
            "Outfit owner is required"
        }

        require(
            outfit.status == "DRAFT" ||
                    outfit.status == "SAVED"
        ) {
            "Invalid outfit status"
        }

        val itemIds = clothingItemIds.distinct()

        if (outfit.status == "SAVED") {
            require(itemIds.isNotEmpty()) {
                "A saved outfit must contain clothing items"
            }
        }

        validateClothingOwnership(
            userId = userId,
            itemIds = itemIds
        )

        val outfitId = if (outfit.outfitId == 0) {

            insertOutfit(outfit).toInt()

        } else {

            checkNotNull(
                getOutfitById(
                    outfitId = outfit.outfitId,
                    userId = userId
                )
            ) {
                "Outfit not found for this user"
            }

            check(
                updateOutfitStatus(
                    outfitId = outfit.outfitId,
                    userId = userId,
                    status = outfit.status
                ) == 1
            )

            outfit.outfitId
        }

        writeOutfitItems(
            outfitId = outfitId,
            userId = userId,
            itemIds = itemIds
        )

        return outfitId.toLong()
    }

    @Transaction
    open suspend fun replaceOutfitItems(
        outfitId: Int,
        clothingItemIds: List<Int>,
        userId: Long
    ) {

        val outfit = checkNotNull(
            getOutfitById(outfitId, userId)
        )

        val itemIds = clothingItemIds.distinct()

        if (outfit.status == "SAVED") {
            require(itemIds.isNotEmpty())
        }

        validateClothingOwnership(
            userId = userId,
            itemIds = itemIds
        )

        writeOutfitItems(
            outfitId = outfitId,
            userId = userId,
            itemIds = itemIds
        )
    }

    private suspend fun validateClothingOwnership(
        userId: Long,
        itemIds: List<Int>
    ) {

        if (itemIds.isEmpty()) return

        require(
            countOwnedClothingItems(
                userId = userId,
                itemIds = itemIds
            ) == itemIds.size
        ) {
            "Clothing items must belong to the outfit owner"
        }
    }

    private suspend fun writeOutfitItems(
        outfitId: Int,
        userId: Long,
        itemIds: List<Int>
    ) {

        clearOutfitItems(
            outfitId = outfitId,
            userId = userId
        )

        if (itemIds.isNotEmpty()) {

            insertOutfitItems(
                itemIds.map { itemId ->
                    OutfitItemEntity(
                        outfitId = outfitId,
                        clothingItemId = itemId
                    )
                }
            )
        }
    }
}