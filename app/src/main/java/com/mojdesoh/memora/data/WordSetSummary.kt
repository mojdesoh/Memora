package com.mojdesoh.memora.data

import androidx.room.Embedded

data class WordSetSummary(
    @Embedded val wordSet: WordSet,
    val totalCount: Int,
    val dueCount: Int
)
