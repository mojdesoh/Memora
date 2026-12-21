package com.mojdesoh.memora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordSetDao {

    @Insert
    suspend fun insert(wordSet: WordSet): Long

    @Query("SELECT * FROM word_sets ORDER BY createdAt DESC")
    fun getAll(): Flow<List<WordSet>>

    @Query(
        """
        SELECT ws.*,
        (SELECT COUNT(*) FROM cards c WHERE c.wordSetId = ws.id) AS totalCount,
        (SELECT COUNT(*) FROM cards c WHERE c.wordSetId = ws.id AND c.nextReviewAt <= :now) AS dueCount
        FROM word_sets ws
        ORDER BY ws.createdAt DESC
        """
    )
    fun getSummaries(now: Long): Flow<List<WordSetSummary>>
}
