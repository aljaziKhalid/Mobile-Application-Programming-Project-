package com.mystiq.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "outfits",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"])
    ]
)
data class OutfitEntity(
    @PrimaryKey(autoGenerate = true)
    val outfitId: Int = 0,

    @ColumnInfo(defaultValue = "'SAVED'")
    val status: String = "SAVED",

    val userId: Long? = null
)