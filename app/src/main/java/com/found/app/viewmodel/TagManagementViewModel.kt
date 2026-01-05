package com.found.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.found.app.data.database.FoundDatabase
import com.found.app.data.entity.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TagManagementUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class TagManagementViewModel(application: Application) : AndroidViewModel(application) {
    private val database = FoundDatabase.getDatabase(application)
    private val tagDao = database.tagDao()

    private val _tags = MutableStateFlow<List<Tag>>(emptyList())
    val tags: StateFlow<List<Tag>> = _tags.asStateFlow()

    private val _uiState = MutableStateFlow(TagManagementUiState())
    val uiState: StateFlow<TagManagementUiState> = _uiState.asStateFlow()

    init {
        loadTags()
    }

    fun loadTags() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                tagDao.getAllTags().collect { tagList ->
                    _tags.value = tagList
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "加载标签失败: ${e.message}"
                )
            }
        }
    }

    fun addTag(name: String, icon: String, color: String, category: String) {
        viewModelScope.launch {
            try {
                val tag = Tag(
                    name = name,
                    icon = icon,
                    color = color,
                    category = category
                )
                tagDao.insertTag(tag)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "添加标签失败: ${e.message}"
                )
            }
        }
    }

    fun updateTag(id: Int, name: String, icon: String, color: String, category: String) {
        viewModelScope.launch {
            try {
                val existingTag = _tags.value.find { it.id == id }
                if (existingTag != null) {
                    val updatedTag = existingTag.copy(
                        name = name,
                        icon = icon,
                        color = color,
                        category = category
                    )
                    tagDao.updateTag(updatedTag)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "更新标签失败: ${e.message}"
                )
            }
        }
    }

    fun deleteTag(id: Int) {
        viewModelScope.launch {
            try {
                val tag = _tags.value.find { it.id == id }
                if (tag != null) {
                    tagDao.deleteTag(tag)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "删除标签失败: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}