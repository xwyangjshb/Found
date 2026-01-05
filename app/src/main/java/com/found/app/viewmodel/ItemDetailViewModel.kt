package com.found.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.found.app.data.database.FoundDatabase
import com.found.app.data.entity.ItemWithDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ItemDetailUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class ItemDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val database = FoundDatabase.getDatabase(application)
    private val itemDao = database.itemDao()

    private val _itemWithDetails = MutableStateFlow<ItemWithDetails?>(null)
    val itemWithDetails: StateFlow<ItemWithDetails?> = _itemWithDetails.asStateFlow()

    private val _uiState = MutableStateFlow(ItemDetailUiState())
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    fun loadItem(itemId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val item = itemDao.getItemWithDetails(itemId.toLong())
                _itemWithDetails.value = item
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "加载物品详情失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun deleteItem() {
        viewModelScope.launch {
            try {
                _itemWithDetails.value?.let { itemWithDetails ->
                    itemDao.deleteItem(itemWithDetails.item)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "删除物品失败: ${e.message}"
                )
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            try {
                _itemWithDetails.value?.let { itemWithDetails ->
                    val updatedItem = itemWithDetails.item.copy(
                        isFavorite = !itemWithDetails.item.isFavorite,
                        updatedAt = System.currentTimeMillis()
                    )
                    itemDao.updateItem(updatedItem)
                    
                    // 更新本地状态
                    _itemWithDetails.value = itemWithDetails.copy(item = updatedItem)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "更新收藏状态失败: ${e.message}"
                )
            }
        }
    }

    fun toggleArchive() {
        viewModelScope.launch {
            try {
                _itemWithDetails.value?.let { itemWithDetails ->
                    val updatedItem = itemWithDetails.item.copy(
                        isArchived = !itemWithDetails.item.isArchived,
                        updatedAt = System.currentTimeMillis()
                    )
                    itemDao.updateItem(updatedItem)
                    
                    // 更新本地状态
                    _itemWithDetails.value = itemWithDetails.copy(item = updatedItem)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "更新归档状态失败: ${e.message}"
                )
            }
        }
    }

    fun updateImagePath(imagePath: String) {
        viewModelScope.launch {
            try {
                _itemWithDetails.value?.let { itemWithDetails ->
                    val updatedItem = itemWithDetails.item.copy(
                        imagePath = imagePath,
                        updatedAt = System.currentTimeMillis()
                    )
                    itemDao.updateItem(updatedItem)
                    
                    // 更新本地状态
                    _itemWithDetails.value = itemWithDetails.copy(item = updatedItem)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "更新图片失败: ${e.message}"
                )
            }
        }
    }
}