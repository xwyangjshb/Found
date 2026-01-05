package com.found.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.found.app.data.database.FoundDatabase
import com.found.app.data.entity.ItemWithDetails
import com.found.app.data.entity.Location
import com.found.app.data.entity.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = FoundDatabase.getDatabase(application)
    private val itemDao = database.itemDao()
    private val locationDao = database.locationDao()
    private val tagDao = database.tagDao()
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _recentItems = MutableStateFlow<List<ItemWithDetails>>(emptyList())
    val recentItems: StateFlow<List<ItemWithDetails>> = _recentItems.asStateFlow()
    
    private val _popularTags = MutableStateFlow<List<Tag>>(emptyList())
    val popularTags: StateFlow<List<Tag>> = _popularTags.asStateFlow()
    
    private val _frequentLocations = MutableStateFlow<List<Location>>(emptyList())
    val frequentLocations: StateFlow<List<Location>> = _frequentLocations.asStateFlow()
    
    init {
        loadData()
        initializeDefaultData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            // 加载最近添加的物品
            itemDao.getAllItemsWithDetails().collect { items ->
                _recentItems.value = items.take(5) // 只显示最近5个
            }
        }
        
        viewModelScope.launch {
            // 加载热门标签
            tagDao.getAllTags().collect { tags ->
                _popularTags.value = tags.take(6) // 只显示6个标签
            }
        }
        
        viewModelScope.launch {
            // 加载常用位置
            locationDao.getAllLocations().collect { locations ->
                _frequentLocations.value = locations.take(4) // 只显示4个位置
            }
        }
    }
    
    private fun initializeDefaultData() {
        viewModelScope.launch {
            // 检查是否已有数据，如果没有则创建默认数据
            val existingTags = tagDao.getAllTags()
            val existingLocations = locationDao.getAllLocations()
            
            // 创建默认标签
            if (_popularTags.value.isEmpty()) {
                val defaultTags = listOf(
                    Tag(name = "重要", color = "#F44336"),
                    Tag(name = "电子产品", color = "#2196F3"),
                    Tag(name = "文档", color = "#4CAF50"),
                    Tag(name = "工具", color = "#FF9800"),
                    Tag(name = "药品", color = "#9C27B0"),
                    Tag(name = "备用", color = "#607D8B")
                )
                
                defaultTags.forEach { tag ->
                    tagDao.insertTag(tag)
                }
            }
            
            // 创建默认位置
            if (_frequentLocations.value.isEmpty()) {
                val defaultLocations = listOf(
                    Location(name = "客厅", description = "客厅储物空间"),
                    Location(name = "卧室", description = "卧室储物空间"),
                    Location(name = "厨房", description = "厨房储物空间"),
                    Location(name = "书房", description = "书房储物空间")
                )
                
                defaultLocations.forEach { location ->
                    locationDao.insertLocation(location)
                }
            }
        }
    }
    
    fun getItemCount(): Int {
        return _recentItems.value.size
    }
    
    fun getLocationCount(): Int {
        return _frequentLocations.value.size
    }
    
    fun getTagCount(): Int {
        return _popularTags.value.size
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)