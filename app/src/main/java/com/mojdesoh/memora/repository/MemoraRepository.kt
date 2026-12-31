package com.mojdesoh.memora.repository

import com.mojdesoh.memora.data.Card
import com.mojdesoh.memora.data.CardDao
import com.mojdesoh.memora.data.ImportParser
import com.mojdesoh.memora.data.Rating
import com.mojdesoh.memora.data.WordSet
import com.mojdesoh.memora.data.WordSetDao
import com.mojdesoh.memora.data.WordSetSummary
import kotlinx.coroutines.flow.Flow
import java.time.Duration

class MemoraRepository(
    private val wordSetDao: WordSetDao,
    private val cardDao: CardDao
) {

    fun wordSetSummaries(now: Long = System.currentTimeMillis()): Flow<List<WordSetSummary>> =
        wordSetDao.getSummaries(now)

    suspend fun getWordSet(id: Long): WordSet? = wordSetDao.getById(id)

    fun dueCards(wordSetId: Long, now: Long = System.currentTimeMillis()): Flow<List<Card>> =
        cardDao.getDueCards(wordSetId, now)

    fun allCardsForWordSet(wordSetId: Long): Flow<List<Card>> =
        cardDao.getAllCardsForWordSet(wordSetId)

    suspend fun createWordSetWithCards(name: String, rows: List<ImportParser.ParsedRow>): Long {
        val wordSetId = wordSetDao.insert(WordSet(name = name))
        addCardsToSet(wordSetId, rows)
        return wordSetId
    }

    suspend fun addCardsToSet(wordSetId: Long, rows: List<ImportParser.ParsedRow>) {
        val now = System.currentTimeMillis()
        val cards = rows.map { row ->
            Card(
                wordSetId = wordSetId,
                word = row.word,
                translation = row.translation,
                sampleSentence = row.sampleSentence,
                nextReviewAt = now
            )
        }
        cardDao.insertAll(cards)
    }

    suspend fun renameWordSet(wordSetId: Long, name: String) {
        wordSetDao.rename(wordSetId, name)
    }

    suspend fun deleteWordSet(wordSetId: Long) {
        wordSetDao.delete(wordSetId)
    }

    suspend fun rateCard(card: Card, rating: Rating, note: String?) {
        val newEasyStreak = if (rating == Rating.EASY) card.easyStreak + 1 else 0
        val retired = rating == Rating.EASY && newEasyStreak >= 3
        val intervalMillis = when {
            rating == Rating.EASY && newEasyStreak == 1 -> Duration.ofDays(4).toMillis()
            rating == Rating.EASY && newEasyStreak == 2 -> Duration.ofDays(8).toMillis()
            rating == Rating.EASY -> 0L
            else -> rating.interval.toMillis()
        }
        val updated = card.copy(
            nextReviewAt = System.currentTimeMillis() + intervalMillis,
            lastRating = rating.name,
            reviewCount = card.reviewCount + 1,
            note = note,
            easyStreak = newEasyStreak,
            retired = retired
        )
        cardDao.update(updated)
    }
}
