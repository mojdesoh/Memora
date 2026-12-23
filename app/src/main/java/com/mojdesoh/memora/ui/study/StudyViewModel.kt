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

    private val _reviewedCount = MutableStateFlow(0)
    val reviewedCount: StateFlow<Int> = _reviewedCount

    fun flip() {
        _isFlipped.value = true
    }

    fun rate(card: Card, rating: Rating, note: String?) {
        viewModelScope.launch {
            repository.rateCard(card, rating, note)
            _reviewedCount.value += 1
            _isFlipped.value = false
        }
    }
}
