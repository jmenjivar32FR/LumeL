package com.lumel.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reading_sessions",

    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["bookId", "startedAtEpochMillis"])
    ]
)
data class ReadingSessionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val bookId: Long,

    val startPage: Int,

    val endPage: Int?,

    val startedAtEpochMillis: Long,

    val finishedAtEpochMillis: Long?,

    val accumulatedDurationMillis: Long,

    val runningSinceElapsedRealtimeMillis: Long?,

    val status: String
)