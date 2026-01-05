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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = FoundDatabase.getDatabase(application)
    private val itemDao = database.itemDao()
    private val locationDao = database.locationDao()
    private val tagDao = database.tagDao()
    
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    private val _searchResults = MutableStateFlow<List<ItemWithDetails>>(emptyList())
    val searchResults: StateFlow<List<ItemWithDetails>> = _searchResults.asStateFlow()
    
    private val _allTags = MutableStateFlow<List<Tag>>(emptyList())
    val allTags: StateFlow<List<Tag>> = _allTags.asStateFlow()
    
    private val _allLocations = MutableStateFlow<List<Location>>(emptyList())
    val allLocations: StateFlow<List<Location>> = _allLocations.asStateFlow()
    
    init {
        loadFilters()
        loadAllItems()
    }
    
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        performSearch()
    }
    
    fun toggleTagFilter(tag: Tag) {
        val currentTags = _uiState.value.selectedTags.toMutableList()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        _uiState.value = _uiState.value.copy(selectedTags = currentTags)
        performSearch()
    }
    
    fun toggleLocationFilter(location: Location) {
        val currentLocations = _uiState.value.selectedLocations.toMutableList()
        if (currentLocations.contains(location)) {
            currentLocations.remove(location)
        } else {
            currentLocations.add(location)
        }
        _uiState.value = _uiState.value.copy(selectedLocations = currentLocations)
        performSearch()
    }
    
    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedTags = emptyList(),
            selectedLocations = emptyList()
        )
        performSearch()
    }
    
    private fun loadFilters() {
        viewModelScope.launch {
            tagDao.getAllTags().collect { tags: List<Tag> ->
                _allTags.value = tags
            }
        }
        
        viewModelScope.launch {
            locationDao.getAllLocations().collect { locations: List<Location> ->
                _allLocations.value = locations
            }
        }
    }
    
    private fun loadAllItems() {
        viewModelScope.launch {
            itemDao.getAllItemsWithDetails().collect { items: List<ItemWithDetails> ->
                if (_uiState.value.searchQuery.isEmpty() && 
                    _uiState.value.selectedTags.isEmpty() && 
                    _uiState.value.selectedLocations.isEmpty()) {
                    _searchResults.value = items
                }
            }
        }
    }
    
    private fun performSearch() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val query = _uiState.value.searchQuery
                val selectedTags = _uiState.value.selectedTags
                val selectedLocations = _uiState.value.selectedLocations
                
                val results = when {
                    // 如果有搜索关键词
                    query.isNotEmpty() -> {
                        itemDao.searchItems("%$query%").first().let { items: List<ItemWithDetails> ->
                            filterByTagsAndLocations(items, selectedTags, selectedLocations)
                        }
                    }
                    // 如果只有筛选条件
                    selectedTags.isNotEmpty() || selectedLocations.isNotEmpty() -> {
                        itemDao.getAllItemsWithDetails().first().let { allItems: List<ItemWithDetails> ->
                            filterByTagsAndLocations(allItems, selectedTags, selectedLocations)
                        }
                    }
                    // 如果没有任何条件，显示所有物品
                    else -> {
                        itemDao.getAllItemsWithDetails().first()
                    }
                }
                
                _searchResults.value = results
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
    
    private fun filterByTagsAndLocations(
        items: List<ItemWithDetails>,
        selectedTags: List<Tag>,
        selectedLocations: List<Location>
    ): List<ItemWithDetails> {
        return items.filter { item ->
            val matchesTags = if (selectedTags.isEmpty()) {
                true
            } else {
                selectedTags.any { selectedTag ->
                    item.tags.any { itemTag -> itemTag.id == selectedTag.id }
                }
            }
            
            val matchesLocations = if (selectedLocations.isEmpty()) {
                true
            } else {
                selectedLocations.any { selectedLocation ->
                    item.location?.id == selectedLocation.id
                }
            }
            
            matchesTags && matchesLocations
        }
    }
}

data class SearchUiState(
    val searchQuery: String = "",
    val selectedTags: List<Tag> = emptyList(),
    val selectedLocations: List<Location> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)