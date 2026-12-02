package com.example.bible.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bible.domain.model.Bookmark

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "verse_id") val verseId: Int,
    @ColumnInfo(name = "book_name") val bookName: String,
    @ColumnInfo(name = "chapter") val chapter: Int,
    @ColumnInfo(name = "verse_number") val verseNumber: Int,
    @ColumnInfo(name = "verse_text") val verseText: String,
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),
) {
    fun toDomain(): Bookmark = Bookmark(
        id = id,
        verseId = verseId,
        bookName = bookName,
        chapter = chapter,
        verseNumber = verseNumber,
        verseText = verseText,
        note = note,
        timestamp = timestamp,
    )

    companion object {
        fun fromDomain(bookmark: Bookmark): BookmarkEntity = BookmarkEntity(
            id = bookmark.id,
            verseId = bookmark.verseId,
            bookName = bookmark.bookName,
            chapter = bookmark.chapter,
            verseNumber = bookmark.verseNumber,
            verseText = bookmark.verseText,
            note = bookmark.note,
            timestamp = bookmark.timestamp,
        )
    }
}
