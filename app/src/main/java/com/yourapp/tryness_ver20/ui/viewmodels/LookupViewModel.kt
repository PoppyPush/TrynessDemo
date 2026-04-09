package com.yourapp.tryness_ver20.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.sqlite.DatabaseHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LookupViewModel(private val dbHelper: DatabaseHelper) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<Card>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    fun search(query: String) {
        viewModelScope.launch {
            if (query.length > 1) { // Only search if query is 2+ characters
                _searchResults.value = dbHelper.searchAllCards(query)
            }
        }
    }
}

class LookupViewModelFactory(private val dbHelper: DatabaseHelper) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LookupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LookupViewModel(dbHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
