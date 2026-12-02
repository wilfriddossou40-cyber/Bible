package com.example.bible.data.repository

import com.example.bible.data.local.dao.BibleDao
import com.example.bible.data.local.entity.BookmarkEntity
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Bookmark
import com.example.bible.domain.model.Verse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BibleRepository(private val dao: BibleDao) {

    fun getAllBooks(): Flow<List<Book>> {
        return dao.getAllBooks().map { list -> list.map { it.toDomain() } }
    }

    fun getBooksByTestament(testament: String): Flow<List<Book>> {
        return dao.getBooksByTestament(testament).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getBookById(bookId: Int): Book? {
        return dao.getBookById(bookId)?.toDomain()
    }

    fun getVersesForChapter(bookId: Int, chapter: Int): Flow<List<Verse>> {
        return dao.getVersesForChapter(bookId, chapter).map { list -> list.map { it.toDomain() } }
    }

    fun searchVerses(query: String): Flow<List<Verse>> {
        return dao.searchVerses(query).map { list -> list.map { it.toDomain() } }
    }

    fun getRandomVerse(): Flow<Verse?> {
        return dao.getRandomVerse().map { it?.toDomain() }
    }

    fun getAllBookmarks(): Flow<List<Bookmark>> {
        return dao.getAllBookmarks().map { list -> list.map { it.toDomain() } }
    }

    suspend fun addBookmark(bookmark: Bookmark) {
        dao.insertBookmark(BookmarkEntity.fromDomain(bookmark))
    }

    suspend fun removeBookmark(bookmark: Bookmark) {
        dao.deleteBookmark(BookmarkEntity.fromDomain(bookmark))
    }

    suspend fun removeBookmarkByVerseId(verseId: Int) {
        dao.deleteBookmarkByVerseId(verseId)
    }

    fun isBookmarked(verseId: Int): Flow<Boolean> {
        return dao.isBookmarked(verseId)
    }
}
