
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
    val lastWornEpochMillis: Long?,
    val lastWearLogId: Int?
)

data class CategoryCountStat(
    val categoryId: Int,
    val categoryName: String,
    val itemCount: Int
)

data class ColorCountStat(
    val color: String,
    val itemCount: Int
)

@Dao
interface WearLogDao {

    // Insert a new wear record
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWearLog(log: WearLogEntity): Long

    // Update the date of an existing wear record
    @Query("""
        UPDATE wear_logs
        SET wornAtEpochMillis = :newDateMillis
        WHERE wearLogId = :wearLogId
    """)
    suspend fun updateWearLogDate(
        wearLogId: Int,
        newDateMillis: Long
    )

    // Delete one specific wear record
    @Query("""
        DELETE FROM wear_logs
        WHERE wearLogId = :wearLogId
    """)
    suspend fun deleteWearLogById(wearLogId: Int)

    // Clear wear records for one item belonging to one user
    @Query("""
        DELETE FROM wear_logs
        WHERE userId = :userId
        AND clothingItemId = :itemId
    """)
    suspend fun clearWearLogsForItem(
        userId: Long,
        itemId: Int
    )

    // Observe all clothing items and their wear statistics
    @Query("""
        SELECT
            c.id AS clothingItemId,
            c.name AS name,
            c.color AS color,
            c.imageUri AS imageUri,
            c.categoryId AS categoryId,
            COUNT(w.wearLogId) AS wearCount,
            MAX(w.wornAtEpochMillis) AS lastWornEpochMillis,
            (
                SELECT w2.wearLogId
                FROM wear_logs w2
                WHERE w2.clothingItemId = c.id
                  AND w2.userId = :userId
                ORDER BY w2.wornAtEpochMillis DESC, w2.wearLogId DESC
                LIMIT 1
            ) AS lastWearLogId
        FROM clothing_items c
        INNER JOIN category cat
            ON cat.categoryId = c.categoryId
        LEFT JOIN wear_logs w
            ON c.id = w.clothingItemId
            AND w.userId = :userId
        WHERE cat.userId = :userId
            AND c.isArchived = 0
        GROUP BY c.id
        ORDER BY wearCount DESC, lastWornEpochMillis DESC
    """)
    fun observeWearTrackerItems(
        userId: Long
    ): Flow<List<WearTrackerRow>>

    // Observe items not worn during the specified period
    @Query("""
        SELECT
            c.id AS clothingItemId,
            c.name AS name,
            c.color AS color,
            c.imageUri AS imageUri,
            c.categoryId AS categoryId,
            COUNT(w.wearLogId) AS wearCount,
            MAX(w.wornAtEpochMillis) AS lastWornEpochMillis,
            (
                SELECT w2.wearLogId
                FROM wear_logs w2
                WHERE w2.clothingItemId = c.id
                  AND w2.userId = :userId
                ORDER BY w2.wornAtEpochMillis DESC, w2.wearLogId DESC
                LIMIT 1
            ) AS lastWearLogId
        FROM clothing_items c
        INNER JOIN category cat
            ON cat.categoryId = c.categoryId
        LEFT JOIN wear_logs w
            ON c.id = w.clothingItemId
            AND w.userId = :userId
        WHERE cat.userId = :userId
            AND c.isArchived = 0
        GROUP BY c.id
        HAVING MAX(w.wornAtEpochMillis) IS NULL
            OR MAX(w.wornAtEpochMillis) < :thresholdMillis
    """)
    fun observeNotWornSince(
        userId: Long,
        thresholdMillis: Long
    ): Flow<List<WearTrackerRow>>

    // Observe clothing counts by category
    @Query("""
        SELECT
            cat.categoryId AS categoryId,
            cat.name AS categoryName,
            COUNT(c.id) AS itemCount
        FROM category cat
        LEFT JOIN clothing_items c
            ON cat.categoryId = c.categoryId
            AND c.isArchived = 0
        WHERE cat.userId = :userId
        GROUP BY cat.categoryId
    """)
    fun observeCategoryCounts(
        userId: Long
    ): Flow<List<CategoryCountStat>>

    // Observe clothing counts by color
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
    fun observeColorCounts(
        userId: Long
    ): Flow<List<ColorCountStat>>
}
