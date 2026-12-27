package com.mojdesoh.memora.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mojdesoh.memora.data.Card
import com.mojdesoh.memora.data.Rating
import com.mojdesoh.memora.data.tickerFlow
import com.mojdesoh.memora.repository.MemoraRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val DUE_CHECK_INTERVAL_MS = 10_000L
private const val BATCH_SIZE = 20

data class BatchSummary(
    val easy: Int = 0,
    val ok: Int = 0,
    val difficult: Int = 0,
    val monster: Int = 0
) {
    val total: Int get() = easy + ok + difficult + monster
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(
    private val repository: MemoraRepository,
    private val wordSetId: Long
) : ViewModel() {

    private val dueCards: StateFlow<List<Card>> =
        tickerFlow(DUE_CHECK_INTERVAL_MS)
            .flatMapLatest { repository.dueCards(wordSetId, now = System.currentTimeMillis()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // The card currently being shown is "pinned" by id so that a newly-due repeat (e.g. a
    // Monster card becoming due again) never yanks the in-progress card away mid-review. A new
    // card is only picked once the pinned one is no longer in the due list (i.e. it was rated).
    private val _currentCard = MutableStateFlow<Card?>(null)
    val currentCard: StateFlow<Card?> = _currentCard

    private val _isFlipped = MutableStateFlow(false)
    val isFlipped: StateFlow<Boolean> = _isFlipped

    private val _hasRevealed = MutableStateFlow(false)
    val hasRevealed: StateFlow<Boolean> = _hasRevealed

    private val _reviewedCount = MutableStateFlow(0)
    val reviewedCount: StateFlow<Int> = _reviewedCount

    private val _batchSummary = MutableStateFlow(BatchSummary())
    val batchSummary: StateFlow<BatchSummary> = _batchSummary

    private val _batchComplete = MutableStateFlow(false)
    val batchComplete: StateFlow<Boolean> = _batchComplete

    init {
        viewModelScope.launch {
            dueCards.collect { cards ->
                val pinnedId = _currentCard.value?.id
                _currentCard.value = cards.firstOrNull { it.id == pinnedId } ?: pickNextCard(cards)
            }
        }
    }

    /**
     * Cards that have already been reviewed before (i.e. due again after a short Monster/
     * Difficult/Ok interval) jump ahead of never-studied cards as soon as they're due — otherwise,
     * in a large library, a repeat would sort behind hundreds of new cards that all share an
     * older "due since import" timestamp and never actually resurface "in about a minute".
     */
    private fun pickNextCard(cards: List<Card>): Card? =
        cards.minWithOrNull(
            compareBy({ card -> if (card.reviewCount > 0) 0 else 1 }, { card -> card.nextReviewAt })
        )

    fun flip() {
        _isFlipped.value = !_isFlipped.value
        if (_isFlipped.value) {
            _hasRevealed.value = true
        }
    }

    fun rate(card: Card, rating: Rating, note: String?) {
        viewModelScope.launch {
            repository.rateCard(card, rating, note)
            _reviewedCount.value += 1
            _isFlipped.value = false
            _hasRevealed.value = false

            _batchSummary.value = _batchSummary.value.let { s ->
                when (rating) {
                    Rating.EASY -> s.copy(easy = s.easy + 1)
                    Rating.OK -> s.copy(ok = s.ok + 1)
                    Rating.DIFFICULT -> s.copy(difficult = s.difficult + 1)
                    Rating.MONSTER -> s.copy(monster = s.monster + 1)
                }
            }
            if (_batchSummary.value.total >= BATCH_SIZE) {
                _batchComplete.value = true
            }
        }
    }

    fun continueBatch() {
        _batchSummary.value = BatchSummary()
        _batchComplete.value = false
    }
}
