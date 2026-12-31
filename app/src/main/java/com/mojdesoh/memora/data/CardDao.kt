package com.mojdesoh.memora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {

    @Insert
    suspend fun insertAll(cards: List<Card>)

    @Update
    suspend fun update(card: Card)

    @Query(
        "SELECT * FROM cards WHERE wordSetId = :wordSetId AND nextReviewAt <= :now AND retired = 0 " +
            "ORDER BY nextReviewAt ASC"
    )
    fun getDueCards(wordSetId: Long, now: Long): Flow<List<Card>>

    @Query("SELECT * FROM cards WHERE wordSetId = :wordSetId ORDER BY id ASC")
    fun getAllCardsForWordSet(wordSetId: Long): Flow<List<Card>>
}
