package com.found.app.data.dao

import androidx.room.*
import com.found.app.data.entity.Item
import com.found.app.data.entity.ItemTagCrossRef
import com.found.app.data.entity.ItemWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    
    @Query("SELECT * FROM items WHERE isArchived = 0 ORDER BY addDate DESC")
    fun getAllItems(): Flow<List<Item>>
    
    @Transaction
    @Query("SELECT * FROM items WHERE isArchived = 0 ORDER BY addDate DESC")
    fun getAllItemsWithDetails(): Flow<List<ItemWithDetails>>
    
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: Int): Item?
    
    @Transaction
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemWithDetailsById(id: Int): ItemWithDetails?
    
    @Transaction
    @Query("SELECT * FROM items WHERE id = :itemId")
    suspend fun getItemWithDetails(itemId: Long): ItemWithDetails?
    
    @Transaction
    @Query("SELECT * FROM items WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchItems(query: String): Flow<List<ItemWithDetails>>
    
    @Query("SELECT * FROM items WHERE locationId = :locationId AND isArchived = 0")
    fun getItemsByLocation(locationId: Int): Flow<List<Item>>
    
    @Insert
    suspend fun insertItem(item: Item): Long
    
    @Update
    suspend fun updateItem(item: Item)
    
    @Delete
    suspend fun deleteItem(item: Item)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItemTagCrossRef(crossRef: ItemTagCrossRef)
    
    @Delete
    suspend fun deleteItemTagCrossRef(crossRef: ItemTagCrossRef)
    
    @Query("DELETE FROM item_tag_cross_ref WHERE itemId = :itemId")
    suspend fun deleteAllTagsForItem(itemId: Int)
}