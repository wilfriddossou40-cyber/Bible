package com.example.bible.ui.ecrans

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible.data.local.BibleDatabase
import com.example.bible.data.repository.BibleRepository
import com.example.bible.domain.model.Bookmark
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BibleRepository = BibleRepository(
        BibleDatabase.getDatabase(application).bibleDao(),
    )

    private val _currentBookId = MutableStateFlow(1) // Genèse
    val currentBookId: StateFlow<Int> = _currentBookId.asStateFlow()

    private val _currentChapter = MutableStateFlow(1)
    val currentChapter: StateFlow<Int> = _currentChapter.asStateFlow()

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
