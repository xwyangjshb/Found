package com.found.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = Location::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String? = null,
    val locationId: Int,
    val photoPath: String? = null,
    val imagePath: String? = null, // 添加imagePath字段
    val videoPath: String? = null,
    val thumbnailPath: String? = null,
    val addDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(), // 添加createdAt字段
    val lastModified: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(), // 添加updatedAt字段
    val isArchived: Boolean = false,
    val isFavorite: Boolean = false, // 添加isFavorite字段
    val priority: Int = 0
)