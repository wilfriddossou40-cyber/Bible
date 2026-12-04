package com.example.bible.data.local

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object VerseOfTheDayHelper {
    fun getDailyVerseId(totalVerses: Int = 31102): Int {
        val dayString = SimpleDateFormat("yyyyDDD", Locale.US).format(Date())
        val dayNumber = dayString.toIntOrNull() ?: 1
        return (dayNumber % totalVerses) + 1
    }
}
