package com.mojdesoh.memora.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = WordSet::class,
            parentColumns = ["id"],
            childColumns = ["wordSetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("wordSetId"), Index("nextReviewAt")]
)
data class Card(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordSetId: Long,
    val word: String,
    val translation: String,
    val createdAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastRating: String? = null,
    val reviewCount: Int = 0,
    val note: String? = null,
    val easyStreak: Int = 0,
    val retired: Boolean = false,
    val sampleSentence: String? = null
)
