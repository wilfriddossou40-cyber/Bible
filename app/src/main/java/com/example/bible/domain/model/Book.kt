package com.example.bible.domain.model

data class Book(
    val id: Int,
    val osis: String,
    val name: String,
    val testament: String,
    val chapters: Int,
)
