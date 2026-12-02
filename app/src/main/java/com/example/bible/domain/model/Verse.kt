package com.example.bible.domain.model

data class Verse(
    val id: Int,
    val bookId: Int,
    val chapter: Int,
    val verseNumber: Int,
    val text: String,
    val isFavorite: Boolean = false,
)
