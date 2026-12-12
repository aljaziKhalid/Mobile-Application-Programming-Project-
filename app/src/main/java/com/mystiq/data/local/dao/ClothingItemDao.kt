package com.mystiq.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mystiq.data.local.entity.ClothingItemEntity
import kotlinx.coroutines.flow.Flow

data class HomeClothingRow(
    val id: Int,
    val name: String,
    val category: String,
    val imageUri: String
)

@Dao
interface ClothingItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ClothingItemEntity): Long


    @Update
    suspend fun updateItem(item: ClothingItemEntity)

    @Delete
    suspend fun deleteItem(item: ClothingItemEntity)

    @Query("SELECT * FROM clothing_items ORDER BY id DESC")
    suspend fun getAllItems(): List<ClothingItemEntity>

    @Query("SELECT * FROM clothing_items WHERE isArchived = 0 ORDER BY id DESC")
    suspend fun getActiveItems(): List<ClothingItemEntity>

    @Query("""
        SELECT
            ci.id AS id,
            ci.name AS name,
            c.name AS category,
            ci.imageUri AS imageUri
        FROM clothing_items AS ci
        INNER JOIN category AS c
            ON ci.categoryId = c.categoryId
        WHERE ci.isArchived = 0
            AND c.userId = :userId
        ORDER BY ci.id DESC
    """)

    fun observeHomeClothing(
        userId: Long
    ): Flow<List<HomeClothingRow>>

    @Query("""
        SELECT COUNT(*)
        FROM clothing_items AS ci
        INNER JOIN category AS c
            ON ci.categoryId = c.categoryId
        WHERE ci.isArchived = 0
            AND c.userId = :userId
    """)
    fun observeActiveItemCountForUser(userId: Long): Flow<Int>
}
