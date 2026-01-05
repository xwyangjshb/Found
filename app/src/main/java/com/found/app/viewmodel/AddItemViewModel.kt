package com.found.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.found.app.data.database.FoundDatabase
import com.found.app.data.entity.Item
import com.found.app.data.entity.Location
import com.found.app.data.entity.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

class AddItemViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = FoundDatabase.getDatabase(application)
    private val itemDao = database.itemDao()
    private val locationDao = database.locationDao()
    private val tagDao = database.tagDao()
    
    private val _uiState = MutableStateFlow(AddItemUiState())
    val uiState: StateFlow<AddItemUiState> = _uiState.asStateFlow()
    
    private val _locations = MutableStateFlow<List<Location>>(emptyList())
    val locations: StateFlow<List<Location>> = _locations.asStateFlow()
    
    private val _tags = MutableStateFlow<List<Tag>>(emptyList())
    val tags: StateFlow<List<Tag>> = _tags.asStateFlow()
    
    init {
        loadLocations()
        loadTags()
    }
    
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }
    
    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }
    
    fun updateImagePath(imagePath: String) {
        _uiState.value = _uiState.value.copy(imagePath = imagePath)
    }
    
    fun selectLocation(location: Location) {
        _uiState.value = _uiState.value.copy(selectedLocation = location)
    }
    
    fun toggleTag(tag: Tag) {
        val currentTags = _uiState.value.selectedTags.toMutableList()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        _uiState.value = _uiState.value.copy(selectedTags = currentTags)
    }
    
    fun saveItem(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val state = _uiState.value
        
        if (state.name.isBlank()) {
            onError("物品名称不能为空")
            return
        }
        
        viewModelScope.launch {
            try {
                val item = Item(
                    name = state.name,
                    description = state.description,
                    locationId = state.selectedLocation?.id ?: 0,
                    imagePath = state.imagePath,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                
                val itemId = itemDao.insertItem(item)
                
                // 添加标签关联
                state.selectedTags.forEach { tag ->
                    itemDao.insertItemTagCrossRef(
                        com.found.app.data.entity.ItemTagCrossRef(
                            itemId = itemId.toInt(),
                            tagId = tag.id
                        )
                    )
                }
                
                // 重置状态
                _uiState.value = AddItemUiState()
                onSuccess()
            } catch (e: Exception) {
                onError("保存失败: ${e.message}")
            }
        }
    }
    
    private fun loadLocations() {
        viewModelScope.launch {
            locationDao.getAllLocations().collect { locationList ->
                _locations.value = locationList
            }
        }
    }
    
    private fun loadTags() {
        viewModelScope.launch {
            tagDao.getAllTags().collect { tagList ->
                _tags.value = tagList
            }
        }
    }
    
    fun createDefaultLocation(name: String) {
        viewModelScope.launch {
            val location = Location(
                name = name,
                description = "默认位置"
            )
            locationDao.insertLocation(location)
        }
    }
    
    fun createDefaultTag(name: String, color: String = "#2196F3") {
        viewModelScope.launch {
            val tag = Tag(
                name = name,
                color = color
            )
            tagDao.insertTag(tag)
        }
    }
}

data class AddItemUiState(
    val name: String = "",
    val description: String = "",
    val imagePath: String = "",
    val selectedLocation: Location? = null,
    val selectedTags: List<Tag> = emptyList(),
    val isLoading: Boolean = false
)