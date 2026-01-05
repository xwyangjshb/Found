package com.found.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class Location(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val parentLocationId: Int? = null,
    val description: String? = null,
    val color: String = "#2196F3"
)