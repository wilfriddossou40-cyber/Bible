package com.example.bible.data.repository

import com.example.bible.data.local.BibleDatabaseHelper
import com.example.bible.data.local.VerseOfTheDayHelper
import com.example.bible.data.local.dao.BookmarkDao
import com.example.bible.data.local.entity.BookmarkEntity
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Bookmark
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class BibleRepository(
    private val bibleHelper: BibleDatabaseHelper,
    private val bookmarkDao: BookmarkDao,
) {

    fun getAllBooks(): Flow<List<Book>> = flow {
        emit(bibleHelper.getAllBooks())
    }.flowOn(Dispatchers.IO)

    fun getBooksByTestament(testament: String): Flow<List<Book>> = flow {
        emit(bibleHelper.getBooksByTestament(testament))
    }.flowOn(Dispatchers.IO)

    fun getBookById(bookId: Int): Flow<Book?> = flow {
        emit(bibleHelper.getAllBooks().find { it.id == bookId })
    }.flowOn(Dispatchers.IO)

    fun getVersesForChapter(bookId: Int, chapter: Int): Flow<List<Verse>> = flow {
        emit(bibleHelper.getVersesForChapter(bookId, chapter))
    }.flowOn(Dispatchers.IO)

    fun searchVerses(query: String): Flow<List<Verse>> = flow {
        emit(bibleHelper.searchVerses(query))
    }.flowOn(Dispatchers.IO)

    fun getRandomVerse(): Flow<Verse?> = flow {
        val totalVerses = 31102
        val dailyId = VerseOfTheDayHelper.getDailyVerseId(totalVerses)
        val verse = bibleHelper.getVerseById(dailyId) ?: bibleHelper.getRandomVerse()
        emit(verse)
    }.flowOn(Dispatchers.IO)

    fun getAllBookmarks(): Flow<List<Bookmark>> {
        return bookmarkDao.getAllBookmarks().map { list -> list.map { it.toDomain() } }
    }

    suspend fun addBookmark(bookmark: Bookmark) {
        bookmarkDao.insertBookmark(BookmarkEntity.fromDomain(bookmark))
    }

    suspend fun removeBookmark(bookmark: Bookmark) {
        bookmarkDao.deleteBookmark(BookmarkEntity.fromDomain(bookmark))
    }

    suspend fun removeBookmarkByVerseId(verseId: Int) {
        bookmarkDao.deleteBookmarkByVerseId(verseId)
    }

    fun isBookmarked(verseId: Int): Flow<Boolean> {
        return bookmarkDao.isBookmarked(verseId)
    }
}
