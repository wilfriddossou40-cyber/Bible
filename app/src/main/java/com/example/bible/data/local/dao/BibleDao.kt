package com.example.bible.data.local.dao

import androidx.room.*
import com.example.bible.data.local.entity.BookEntity
import com.example.bible.data.local.entity.BookmarkEntity
import com.example.bible.data.local.entity.VerseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {

    // --- LIVRES ---
    @Query("SELECT * FROM books ORDER BY id ASC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBookById(bookId: Int): BookEntity?

    @Query("SELECT * FROM books WHERE testament = :testament ORDER BY id ASC")
    fun getBooksByTestament(testament: String): Flow<List<BookEntity>>

    // --- VERSETS ---
    @Query("SELECT * FROM verses WHERE book_id = :bookId AND chapter = :chapter ORDER BY verse ASC")
    fun getVersesForChapter(bookId: Int, chapter: Int): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses WHERE text LIKE '%' || :query || '%' LIMIT 100")
    fun searchVerses(query: String): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses ORDER BY RANDOM() LIMIT 1")
    fun getRandomVerse(): Flow<VerseEntity?>

    // --- FAVORIS ---
    @Query("SELECT * FROM bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE verse_id = :verseId")
    suspend fun deleteBookmarkByVerseId(verseId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE verse_id = :verseId)")
    fun isBookmarked(verseId: Int): Flow<Boolean>
}
