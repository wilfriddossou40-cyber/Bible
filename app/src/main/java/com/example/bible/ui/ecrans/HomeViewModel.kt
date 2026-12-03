package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabaseHelper
import com.example.bible.data.local.UserDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Book
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        bibleHelper = BibleDatabaseHelper(application),
        bookmarkDao = UserDatabase.getDatabase(application).bookmarkDao(),
    )

    private val _selectedTestament = MutableStateFlow("TOUS")
    val selectedTestament: StateFlow<String> = _selectedTestament.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val books: StateFlow<List<Book>> = combine(_selectedTestament, _searchQuery) { filter, query ->
        filter to query
    }.flatMapLatest { (filter, query) ->
        val rawBooksFlow = when (filter) {
            "AT" -> repository.getBooksByTestament("AT")
            "NT" -> repository.getBooksByTestament("NT")
            else -> repository.getAllBooks()
        }
        rawBooksFlow.map { list ->
            if (query.isBlank()) {
                list
            } else {
                list.filter { it.name.contains(query, ignoreCase = true) || it.osis.contains(query, ignoreCase = true) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun selectTestament(testament: String) {
        _selectedTestament.value = testament
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
