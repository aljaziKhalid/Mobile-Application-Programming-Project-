
package com.mystiq.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mystiq.data.local.entity.WearLogEntity
import kotlinx.coroutines.flow.Flow

data class WearTrackerRow(
    val clothingItemId: Int,
    val name: String,
    val color: String,
    val imageUri: String,
    val categoryId: Int,
    val wearCount: Int,
    val lastWornEpochMillis: Long?
)

data class CategoryCountStat(
    val categoryId: Int,
    val itemCount: Int
)

data class ColorCountStat(
    val color: String,
    val itemCount: Int
)

@Dao
interface WearLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWearLog(log: WearLogEntity): Long

    @Query("DELETE FROM wear_logs WHERE wearLogId = :wearLogId")
    suspend fun deleteWearLogById(wearLogId: Int)

    // Wear Tracker: observe the current user's clothing items
    @Query("""
        SELECT
            c.id AS clothingItemId,
            c.name AS name,
            c.color AS color,
            c.imageUri AS imageUri,
            c.categoryId AS categoryId,
            COUNT(w.wearLogId) AS wearCount,
            MAX(w.wornAtEpochMillis) AS lastWornEpochMillis
        FROM clothing_items c
        INNER JOIN category cat
            ON cat.categoryId = c.categoryId
            AND cat.userId = :userId
        LEFT JOIN wear_logs w
            ON c.id = w.clothingItemId
            AND w.userId = :userId
        WHERE c.isArchived = 0
        GROUP BY c.id
        ORDER BY wearCount DESC, lastWornEpochMillis DESC
    """)
    fun observeWearTrackerItems(userId: Long): Flow<List<WearTrackerRow>>

    // Items not worn since a specific date
    @Query("""
        SELECT
            c.id AS clothingItemId,
            c.name AS name,
            c.color AS color,
            c.imageUri AS imageUri,
            c.categoryId AS categoryId,
            COUNT(w.wearLogId) AS wearCount,
            MAX(w.wornAtEpochMillis) AS lastWornEpochMillis
        FROM clothing_items c
        INNER JOIN category cat
            ON cat.categoryId = c.categoryId
            AND cat.userId = :userId
        LEFT JOIN wear_logs w
            ON c.id = w.clothingItemId
            AND w.userId = :userId
        WHERE c.isArchived = 0
        GROUP BY c.id
        HAVING MAX(w.wornAtEpochMillis) IS NULL
            OR MAX(w.wornAtEpochMillis) < :thresholdMillis
    """)
    fun observeNotWornSince(
        userId: Long,
        thresholdMillis: Long
    ): Flow<List<WearTrackerRow>>

    // Spread: clothing count per category
    @Query("""
        SELECT
            cat.categoryId AS categoryId,
            COUNT(c.id) AS itemCount
        FROM category cat
        LEFT JOIN clothing_items c
            ON cat.categoryId = c.categoryId
            AND c.isArchived = 0
        WHERE cat.userId = :userId
        GROUP BY cat.categoryId
    """)
    fun observeCategoryCounts(userId: Long): Flow<List<CategoryCountStat>>

    // Spread: clothing count per color
    @Query("""
        SELECT
            c.color AS color,
            COUNT(c.id) AS itemCount
        FROM clothing_items c
        INNER JOIN category cat
            ON cat.categoryId = c.categoryId
        WHERE cat.userId = :userId
            AND c.isArchived = 0
        GROUP BY c.color
        ORDER BY itemCount DESC
    """)
    fun observeColorCounts(userId: Long): Flow<List<ColorCountStat>>
}
