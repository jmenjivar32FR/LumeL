
package com.lumel.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.lumel.app.data.local.dao.BookDao
import com.lumel.app.data.local.dao.ChapterDao
import com.lumel.app.data.local.dao.ReadingSessionDao

import com.lumel.app.data.local.entity.BookEntity
import com.lumel.app.data.local.entity.ChapterEntity
import com.lumel.app.data.local.entity.ReadingSessionEntity

@Database(
    entities = [
        BookEntity::class,
        ChapterEntity::class,
        ReadingSessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class LumeLDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao

    abstract fun chapterDao(): ChapterDao

    abstract fun readingSessionDao(): ReadingSessionDao

    companion object {

        @Volatile
        private var INSTANCE: LumeLDatabase? = null

        fun getInstance(context: Context): LumeLDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumeLDatabase::class.java,
                    "lumel_database"
                ).build().also { database ->

                    INSTANCE = database
                }
            }
        }
    }
}
