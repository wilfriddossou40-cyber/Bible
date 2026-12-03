package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabaseHelper
import com.example.bible.data.local.UserDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Bookmark
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        bibleHelper = BibleDatabaseHelper(application),
        bookmarkDao = UserDatabase.getDatabase(application).bookmarkDao(),
    )

    private val _currentBookId = MutableStateFlow(1) // Genèse
    val currentBookId: StateFlow<Int> = _currentBookId.asStateFlow()

    private val _currentChapter = MutableStateFlow(1)
    val currentChapter: StateFlow<Int> = _currentChapter.asStateFlow()

    val allBooks: StateFlow<List<Book>> = repository.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val currentBook: StateFlow<Book?> = combine(_currentBookId, allBooks) { bookId, books ->
        books.find { it.id == bookId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentVerses: StateFlow<List<Verse>> = combine(_currentBookId, _currentChapter) { bookId, chapter ->
        bookId to chapter
    }.flatMapLatest { (bookId, chapter) ->
        repository.getVersesForChapter(bookId, chapter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun loadChapter(bookId: Int, chapter: Int) {
        _currentBookId.value = bookId
        _currentChapter.value = chapter
    }

    fun nextChapter() {
        val book = currentBook.value ?: return
        val currentCh = _currentChapter.value
        val booksList = allBooks.value

        if (currentCh < book.chapters) {
            _currentChapter.value = currentCh + 1
        } else {
            val currentIndex = booksList.indexOfFirst { it.id == book.id }
            if (currentIndex != -1 && currentIndex < booksList.size - 1) {
                val nextBook = booksList[currentIndex + 1]
                _currentBookId.value = nextBook.id
                _currentChapter.value = 1
            }
        }
    }

    fun previousChapter() {
        val book = currentBook.value ?: return
        val currentCh = _currentChapter.value
        val booksList = allBooks.value

        if (currentCh > 1) {
            _currentChapter.value = currentCh - 1
        } else {
            val currentIndex = booksList.indexOfFirst { it.id == book.id }
            if (currentIndex > 0) {
                val prevBook = booksList[currentIndex - 1]
                _currentBookId.value = prevBook.id
                _currentChapter.value = prevBook.chapters
            }
        }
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
