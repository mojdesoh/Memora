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

    val dueCards: StateFlow<List<Card>> =
        tickerFlow(DUE_CHECK_INTERVAL_MS)
            .flatMapLatest { repository.dueCards(wordSetId, now = System.currentTimeMillis()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
