
package com.lumel.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lumel.app.data.local.entity.BookEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Transaction
import com.lumel.app.data.local.relation.BookWithChapters

@Dao
interface BookDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(book: BookEntity): Long

    @Update
    suspend fun update(book: BookEntity)

    @Delete
    suspend fun delete(book: BookEntity)

    @Query("SELECT * FROM books ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getById(bookId: Long): BookEntity?

    @Transaction
    @Query("""
    SELECT * FROM books
    ORDER BY createdAtEpochMillis DESC
""")
    fun observeAllWithChapters(): Flow<List<BookWithChapters>>


    @Transaction
    @Query("""
    SELECT * FROM books
    WHERE id = :bookId
    LIMIT 1
""")
    suspend fun getWithChapters(
        bookId: Long
    ): BookWithChapters?

}
