package com.example.firebase.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.data.model.WatchList
import com.example.firebase.data.model.WatchStatus
import com.example.firebase.data.repository.WatchListRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WatchListViewModel : ViewModel() {

    private val repository = WatchListRepository()

    private val _watchLists = MutableStateFlow<List<WatchList>>(emptyList())
    val watchLists: StateFlow<List<WatchList>> = _watchLists.asStateFlow()

    private val _selectedFilter = MutableStateFlow<WatchStatus?>(null)
    val selectedFilter: StateFlow<WatchStatus?> = _selectedFilter.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Load watchlists with realtime updates
    fun loadWatchLists(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getWatchLists(userId).collect { lists ->
                _watchLists.value = lists
                _isLoading.value = false
            }
        }
    }

    // Get filtered watchlists
    fun getFilteredWatchLists(): List<WatchList> {
        val filter = _selectedFilter.value
        return if (filter == null) {
            _watchLists.value
        } else {
            _watchLists.value.filter { it.status == filter.name }
        }
    }

    // Set filter
    fun setFilter(filter: WatchStatus?) {
        _selectedFilter.value = filter
    }

    // Add new watchlist
    fun addWatchList(
        userId: String,
        title: String,
        type: String,
        status: String,
        rating: Float,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addWatchList(userId, title, type, status, rating, notes)
        }
    }

    // Update watchlist
    fun updateWatchList(
        userId: String,
        watchListId: String,
        title: String,
        type: String,
        status: String,
        rating: Float,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateWatchList(userId, watchListId, title, type, status, rating, notes)
        }
    }

    // Quick update status
    fun updateStatus(userId: String, watchListId: String, status: String) {
        viewModelScope.launch {
            repository.updateStatus(userId, watchListId, status)
        }
    }

    // Quick update rating
    fun updateRating(userId: String, watchListId: String, rating: Float) {
        viewModelScope.launch {
            repository.updateRating(userId, watchListId, rating)
        }
    }

    // Delete watchlist
    fun deleteWatchList(userId: String, watchListId: String) {
        viewModelScope.launch {
            repository.deleteWatchList(userId, watchListId)
        }
    }

    // Get single watchlist by ID
    fun getWatchListById(watchListId: String): WatchList? {
        return _watchLists.value.find { it.id == watchListId }
    }
}