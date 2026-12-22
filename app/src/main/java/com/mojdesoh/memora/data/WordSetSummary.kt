package com.mojdesoh.memora.data

import androidx.room.Embedded

data class WordSetSummary(
    @Embedded val wordSet: WordSet,
    val totalCount: Int,
    val dueCount: Int,
    val masteredCount: Int
) {
    val masteredPercent: Int
        get() = if (totalCount == 0) 0 else (masteredCount * 100) / totalCount
}
