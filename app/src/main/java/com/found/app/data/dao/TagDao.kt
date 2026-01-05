package com.found.app.data.dao

import androidx.room.*
import com.found.app.data.entity.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<Tag>>
    
    @Query("SELECT * FROM tags WHERE id = :id")
    suspend fun getTagById(id: Int): Tag?
    
    @Query("SELECT * FROM tags WHERE name LIKE '%' || :query || '%'")
    fun searchTags(query: String): Flow<List<Tag>>
    
    @Query("""
        SELECT t.* FROM tags t 
        INNER JOIN item_tag_cross_ref itcr ON t.id = itcr.tagId 
        WHERE itcr.itemId = :itemId
    """)
    suspend fun getTagsForItem(itemId: Int): List<Tag>
    
    @Insert
    suspend fun insertTag(tag: Tag): Long
    
    @Update
    suspend fun updateTag(tag: Tag)
    
    @Delete
    suspend fun deleteTag(tag: Tag)
    
    @Query("SELECT COUNT(*) FROM item_tag_cross_ref WHERE tagId = :tagId")
    suspend fun getItemCountByTag(tagId: Int): Int
}