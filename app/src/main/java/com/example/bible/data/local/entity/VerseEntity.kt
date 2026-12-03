package com.example.bible.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bible.domain.model.Verse

@Entity(tableName = "verses")
data class VerseEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "book_id") val bookId: Int,
    @ColumnInfo(name = "chapter") val chapter: Int,
    @ColumnInfo(name = "verse") val verse: Int,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "lines") val lines: String? = null,
) {
    fun toDomain(isFavorite: Boolean = false): Verse = Verse(
        id = id,
        bookId = bookId,
        chapter = chapter,
        verseNumber = verse,
        text = text,
        isFavorite = isFavorite,
    )
}
