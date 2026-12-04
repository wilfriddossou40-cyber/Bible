package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabaseHelper
import com.example.bible.data.local.UserDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val verses: List<Verse> = emptyList(),
    val matchingBooks: List<Book> = emptyList(),
    val bookNames: Map<Int, String> = emptyMap(),
    val errorMessage: String? = null,
    val hasSearched: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        bibleHelper = BibleDatabaseHelper(application),
        bookmarkDao = UserDatabase.getDatabase(application).bookmarkDao(),
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // debounce à 150ms pour une recherche ultra-rapide et sans lenteur
    val searchState: StateFlow<SearchUiState> = _searchQuery
        .debounce(150)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(SearchUiState(query = query))
            } else {
                flow {
                    emit(SearchUiState(query = query, isLoading = true))
                    val allBooks = repository.getAllBooks().first()
                    val bookNames = allBooks.associate { book: Book -> book.id to book.name }
                    val matchingBooks = allBooks.filter { it.name.contains(query, ignoreCase = true) }
                    val verses = repository.searchVerses(query).first()
                    emit(
                        SearchUiState(
                            query = query,
                            verses = verses,
                            matchingBooks = matchingBooks,
                            bookNames = bookNames,
                            hasSearched = true,
                        ),
                    )
                }.catch { error ->
                    emit(
                        SearchUiState(
                            query = query,
                            errorMessage = error.localizedMessage
                                ?: "Une erreur est survenue pendant la recherche.",
                            hasSearched = true,
                        ),
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchUiState(),
        )

    val verseOfTheDay: StateFlow<Verse?> = repository.getRandomVerse()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
}
