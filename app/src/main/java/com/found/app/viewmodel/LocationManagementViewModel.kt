package com.found.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.found.app.data.database.FoundDatabase
import com.found.app.data.entity.Location
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LocationManagementUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class LocationManagementViewModel(application: Application) : AndroidViewModel(application) {
    private val database = FoundDatabase.getDatabase(application)
    private val locationDao = database.locationDao()

    private val _locations = MutableStateFlow<List<Location>>(emptyList())
    val locations: StateFlow<List<Location>> = _locations.asStateFlow()

    private val _uiState = MutableStateFlow(LocationManagementUiState())
    val uiState: StateFlow<LocationManagementUiState> = _uiState.asStateFlow()

    init {
        loadLocations()
    }

    fun loadLocations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                locationDao.getAllLocations().collect { locationList ->
                    _locations.value = locationList
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "加载位置失败: ${e.message}"
                )
            }
        }
    }

    fun addLocation(name: String, description: String, color: String) {
        viewModelScope.launch {
            try {
                val location = Location(
                    name = name,
                    description = description,
                    color = color
                )
                locationDao.insertLocation(location)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "添加位置失败: ${e.message}"
                )
            }
        }
    }

    fun updateLocation(id: Int, name: String, description: String, color: String) {
        viewModelScope.launch {
            try {
                val location = Location(
                    id = id,
                    name = name,
                    description = description,
                    color = color
                )
                locationDao.updateLocation(location)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "更新位置失败: ${e.message}"
                )
            }
        }
    }

    fun deleteLocation(id: Int) {
        viewModelScope.launch {
            try {
                locationDao.deleteLocationById(id)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "删除位置失败: ${e.message}"
                )
            }
        }
    }
}