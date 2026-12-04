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
class ReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        bibleHelper = BibleDatabaseHelper(application),
        bookmarkDao = UserDatabase.getDatabase(application).bookmarkDao(),
    )

    private val lastRead = ReadingPreferences.getLastRead(application)

    private val _currentBookId = MutableStateFlow(lastRead.first)
    val currentBookId: StateFlow<Int> = _currentBookId.asStateFlow()

    private val _currentChapter = MutableStateFlow(lastRead.third)
    val currentChapter: StateFlow<Int> = _currentChapter.asStateFlow()

    val allBooks: StateFlow<List<Book>> = repository.getAllBooks()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val currentBook: StateFlow<Book?> = combine(_currentBookId, allBooks) { bookId, books ->
        books.find { it.id == bookId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val rawVerses: Flow<List<Verse>> = combine(_currentBookId, _currentChapter) { bookId, chapter ->
        bookId to chapter
    }.flatMapLatest { (bookId, chapter) ->
        repository.getVersesForChapter(bookId, chapter)
    }

    // Combine les versets avec la liste des favoris pour mettre à jour isFavorite en temps réel
    val currentVerses: StateFlow<List<Verse>> = combine(
        rawVerses,
        repository.getAllBookmarks(),
    ) { verses, bookmarks ->
        val bookmarkedIds = bookmarks.map { it.verseId }.toSet()
        verses.map { verse ->
            verse.copy(isFavorite = verse.id in bookmarkedIds)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun loadChapter(bookId: Int, chapter: Int) {
        _currentBookId.value = bookId
        _currentChapter.value = chapter
        val bName = allBooks.value.find { it.id == bookId }?.name ?: ""
        if (bName.isNotEmpty()) {
            ReadingPreferences.saveLastRead(getApplication(), bookId, bName, chapter)
        }
    }

    fun nextChapter() {
        val book = currentBook.value ?: return
        val currentCh = _currentChapter.value
        val booksList = allBooks.value

        val newChapter: Int
        val newBookId: Int

        if (currentCh < book.chapters) {
            newChapter = currentCh + 1
            newBookId = book.id
            _currentChapter.value = newChapter
        } else {
            val currentIndex = booksList.indexOfFirst { it.id == book.id }
            if (currentIndex != -1 && currentIndex < booksList.size - 1) {
                val nextBook = booksList[currentIndex + 1]
                newBookId = nextBook.id
                newChapter = 1
                _currentBookId.value = newBookId
                _currentChapter.value = newChapter
            } else {
                return
            }
        }
        val bName = allBooks.value.find { it.id == newBookId }?.name ?: ""
        if (bName.isNotEmpty()) {
            ReadingPreferences.saveLastRead(getApplication(), newBookId, bName, newChapter)
        }
    }

    fun previousChapter() {
        val book = currentBook.value ?: return
        val currentCh = _currentChapter.value
        val booksList = allBooks.value

        val newChapter: Int
        val newBookId: Int

        if (currentCh > 1) {
            newChapter = currentCh - 1
            newBookId = book.id
            _currentChapter.value = newChapter
        } else {
            val currentIndex = booksList.indexOfFirst { it.id == book.id }
            if (currentIndex > 0) {
                val prevBook = booksList[currentIndex - 1]
                newBookId = prevBook.id
                newChapter = prevBook.chapters
                _currentBookId.value = newBookId
                _currentChapter.value = newChapter
            } else {
                return
            }
        }
        val bName = allBooks.value.find { it.id == newBookId }?.name ?: ""
        if (bName.isNotEmpty()) {
            ReadingPreferences.saveLastRead(getApplication(), newBookId, bName, newChapter)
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
