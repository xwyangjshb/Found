package com.found.app.data.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class ItemWithDetails(
    @Embedded val item: Item,
    @Relation(
        parentColumn = "locationId",
        entityColumn = "id"
    )
    val location: Location,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(ItemTagCrossRef::class, parentColumn = "itemId", entityColumn = "tagId")
    )
    val tags: List<Tag>
)