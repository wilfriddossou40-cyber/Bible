package com.example.bible.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bible.domain.model.Book

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "osis") val osis: String?,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "testament") val testament: String,
    @ColumnInfo(name = "chapters") val chapters: Int,
) {
    fun toDomain(): Book = Book(
        id = id,
        osis = osis ?: "",
        name = name,
        testament = testament,
        chapters = chapters,
    )
}
