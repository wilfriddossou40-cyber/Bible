package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Book
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        BibleDatabase.getDatabase(application).bibleDao(),
    )

    private val _selectedTestament = MutableStateFlow("TOUS")
    val selectedTestament: StateFlow<String> = _selectedTestament.asStateFlow()

    val books: StateFlow<List<Book>> = _selectedTestament
        .flatMapLatest { filter ->
            when (filter) {
                "AT" -> repository.getBooksByTestament("AT")
                "NT" -> repository.getBooksByTestament("NT")
                else -> repository.getAllBooks()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun selectTestament(testament: String) {
        _selectedTestament.value = testament
    }
}
