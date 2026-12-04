package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabaseHelper
import com.example.bible.data.local.ReadingPreferences
import com.example.bible.data.local.UserDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Bookmark
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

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

    private val _lastRead = MutableStateFlow(ReadingPreferences.getLastRead(application))
    val lastRead: StateFlow<Triple<Int, String, Int>> = _lastRead.asStateFlow()

    val allBooks: StateFlow<List<Book>> = repository.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val verseOfTheDay: StateFlow<Verse?> = combine(
        repository.getRandomVerse(),
        repository.getAllBookmarks(),
    ) { verse, bookmarks ->
        verse?.let { v ->
            v.copy(isFavorite = bookmarks.any { it.verseId == v.id })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val verseOfDayBook: StateFlow<Book?> = combine(verseOfTheDay, allBooks) { verse, books ->
        verse?.let { v -> books.find { it.id == v.bookId } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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

    fun refreshLastRead() {
        _lastRead.value = ReadingPreferences.getLastRead(getApplication())
    }

    fun selectTestament(testament: String) {
        _selectedTestament.value = testament
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(verse: Verse, bookName: String) {
        viewModelScope.launch {
            if (verse.isFavorite) {
                repository.removeBookmarkByVerseId(verse.id)
            } else {
                repository.addBookmark(
                    Bookmark(
                        verseId = verse.id,
                        bookName = bookName,
                        chapter = verse.chapter,
                        verseNumber = verse.verseNumber,
                        verseText = verse.text,
                    ),
                )
            }
        }
    }
}
