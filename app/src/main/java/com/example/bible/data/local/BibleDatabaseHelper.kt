package com.example.bible.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.bible.domain.model.Book
import com.example.bible.domain.model.Verse
import java.io.File
import java.io.FileOutputStream

class BibleDatabaseHelper(private val context: Context) {

    private val dbName = "bible_lsg1910.sqlite"

    private fun getDatabase(): SQLiteDatabase {
        val dbFile = context.getDatabasePath(dbName)
        if (!dbFile.exists()) {
            copyDatabaseFromAssets(dbFile)
        }
        return SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    private fun copyDatabaseFromAssets(dbFile: File) {
        dbFile.parentFile?.mkdirs()
        context.assets.open("databases/$dbName").use { input ->
            FileOutputStream(dbFile).use { output ->
                input.copyTo(output)
            }
        }
    }

    fun getAllBooks(): List<Book> {
        val list = mutableListOf<Book>()
        val db = getDatabase()
        db.rawQuery("SELECT id, osis, name, testament, chapters FROM books ORDER BY id ASC", null).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val osisIndex = cursor.getColumnIndexOrThrow("osis")
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val testamentIndex = cursor.getColumnIndexOrThrow("testament")
            val chaptersIndex = cursor.getColumnIndexOrThrow("chapters")

            while (cursor.moveToNext()) {
                list.add(
                    Book(
                        id = cursor.getInt(idIndex),
                        osis = cursor.getString(osisIndex) ?: "",
                        name = cursor.getString(nameIndex) ?: "",
                        testament = cursor.getString(testamentIndex) ?: "",
                        chapters = cursor.getInt(chaptersIndex),
                    ),
                )
            }
        }
        db.close()
        return list
    }

    fun getBooksByTestament(testament: String): List<Book> {
        val list = mutableListOf<Book>()
        val db = getDatabase()
        db.rawQuery(
            "SELECT id, osis, name, testament, chapters FROM books WHERE testament = ? ORDER BY id ASC",
            arrayOf(testament),
        ).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val osisIndex = cursor.getColumnIndexOrThrow("osis")
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val testamentIndex = cursor.getColumnIndexOrThrow("testament")
            val chaptersIndex = cursor.getColumnIndexOrThrow("chapters")

            while (cursor.moveToNext()) {
                list.add(
                    Book(
                        id = cursor.getInt(idIndex),
                        osis = cursor.getString(osisIndex) ?: "",
                        name = cursor.getString(nameIndex) ?: "",
                        testament = cursor.getString(testamentIndex) ?: "",
                        chapters = cursor.getInt(chaptersIndex),
                    ),
                )
            }
        }
        db.close()
        return list
    }

    fun getVersesForChapter(bookId: Int, chapter: Int): List<Verse> {
        val list = mutableListOf<Verse>()
        val db = getDatabase()
        db.rawQuery(
            "SELECT id, book_id, chapter, verse, text FROM verses WHERE book_id = ? AND chapter = ? ORDER BY verse ASC",
            arrayOf(bookId.toString(), chapter.toString()),
        ).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val bookIdIndex = cursor.getColumnIndexOrThrow("book_id")
            val chapterIndex = cursor.getColumnIndexOrThrow("chapter")
            val verseIndex = cursor.getColumnIndexOrThrow("verse")
            val textIndex = cursor.getColumnIndexOrThrow("text")

            while (cursor.moveToNext()) {
                list.add(
                    Verse(
                        id = cursor.getInt(idIndex),
                        bookId = cursor.getInt(bookIdIndex),
                        chapter = cursor.getInt(chapterIndex),
                        verseNumber = cursor.getInt(verseIndex),
                        text = cursor.getString(textIndex) ?: "",
                    ),
                )
            }
        }
        db.close()
        return list
    }

    fun searchVerses(query: String): List<Verse> {
        val list = mutableListOf<Verse>()
        val db = getDatabase()
        db.rawQuery(
            "SELECT id, book_id, chapter, verse, text FROM verses WHERE text LIKE ? LIMIT 100",
            arrayOf("%$query%"),
        ).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val bookIdIndex = cursor.getColumnIndexOrThrow("book_id")
            val chapterIndex = cursor.getColumnIndexOrThrow("chapter")
            val verseIndex = cursor.getColumnIndexOrThrow("verse")
            val textIndex = cursor.getColumnIndexOrThrow("text")

            while (cursor.moveToNext()) {
                list.add(
                    Verse(
                        id = cursor.getInt(idIndex),
                        bookId = cursor.getInt(bookIdIndex),
                        chapter = cursor.getInt(chapterIndex),
                        verseNumber = cursor.getInt(verseIndex),
                        text = cursor.getString(textIndex) ?: "",
                    ),
                )
            }
        }
        db.close()
        return list
    }

    fun getRandomVerse(): Verse? {
        var verse: Verse? = null
        val db = getDatabase()
        db.rawQuery("SELECT id, book_id, chapter, verse, text FROM verses ORDER BY RANDOM() LIMIT 1", null).use { cursor ->
            if (cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndexOrThrow("id")
                val bookIdIndex = cursor.getColumnIndexOrThrow("book_id")
                val chapterIndex = cursor.getColumnIndexOrThrow("chapter")
                val verseIndex = cursor.getColumnIndexOrThrow("verse")
                val textIndex = cursor.getColumnIndexOrThrow("text")

                verse = Verse(
                    id = cursor.getInt(idIndex),
                    bookId = cursor.getInt(bookIdIndex),
                    chapter = cursor.getInt(chapterIndex),
                    verseNumber = cursor.getInt(verseIndex),
                    text = cursor.getString(textIndex) ?: "",
                )
            }
        }
        db.close()
        return verse
    }

    fun getVerseById(verseId: Int): Verse? {
        var verse: Verse? = null
        val db = getDatabase()
        db.rawQuery(
            "SELECT id, book_id, chapter, verse, text FROM verses WHERE id = ? LIMIT 1",
            arrayOf(verseId.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                val idIndex = cursor.getColumnIndexOrThrow("id")
                val bookIdIndex = cursor.getColumnIndexOrThrow("book_id")
                val chapterIndex = cursor.getColumnIndexOrThrow("chapter")
                val verseIndex = cursor.getColumnIndexOrThrow("verse")
                val textIndex = cursor.getColumnIndexOrThrow("text")

                verse = Verse(
                    id = cursor.getInt(idIndex),
                    bookId = cursor.getInt(bookIdIndex),
                    chapter = cursor.getInt(chapterIndex),
                    verseNumber = cursor.getInt(verseIndex),
                    text = cursor.getString(textIndex) ?: "",
                )
            }
        }
        db.close()
        return verse
    }
}
