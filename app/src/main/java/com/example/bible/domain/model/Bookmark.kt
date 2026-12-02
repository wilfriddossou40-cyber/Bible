package com.example.bible.domain.model

data class Bookmark(
    val id: Int = 0,
    val verseId: Int,
    val bookName: String,
    val chapter: Int,
    val verseNumber: Int,
    val verseText: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)
