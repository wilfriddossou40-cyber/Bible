package com.example.bible.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bible.data.local.dao.BibleDao
import com.example.bible.data.local.entity.BookEntity
import com.example.bible.data.local.entity.BookmarkEntity
import com.example.bible.data.local.entity.VerseEntity

@Database(
    entities = [BookEntity::class, VerseEntity::class, BookmarkEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class BibleDatabase : RoomDatabase() {

    abstract fun bibleDao(): BibleDao

    companion object {
        @Volatile
        private var INSTANCE: BibleDatabase? = null

        fun getDatabase(context: Context): BibleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "bible_lsg1910.sqlite",
                )
                    .createFromAsset("databases/bible_lsg1910.sqlite")
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
