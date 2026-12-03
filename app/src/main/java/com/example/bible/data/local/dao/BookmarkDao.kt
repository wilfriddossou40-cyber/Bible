package com.example.bible.data.local.dao

import androidx.room.*
import com.example.bible.data.local.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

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
