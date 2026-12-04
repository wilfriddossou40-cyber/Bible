package com.example.bible.data.local

import android.content.Context

object ReadingPreferences {
    private const val PREF_NAME = "bible_reading_prefs"
    private const val KEY_BOOK_ID = "last_book_id"
    private const val KEY_BOOK_NAME = "last_book_name"
    private const val KEY_CHAPTER = "last_chapter"

    fun saveLastRead(context: Context, bookId: Int, bookName: String, chapter: Int) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt(KEY_BOOK_ID, bookId)
            putString(KEY_BOOK_NAME, bookName)
            putInt(KEY_CHAPTER, chapter)
            apply()
        }
    }

    fun getLastRead(context: Context): Triple<Int, String, Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val bookId = prefs.getInt(KEY_BOOK_ID, 1) // Default: Genèse
        val bookName = prefs.getString(KEY_BOOK_NAME, "Genèse") ?: "Genèse"
        val chapter = prefs.getInt(KEY_CHAPTER, 1)
        return Triple(bookId, bookName, chapter)
    }
}
