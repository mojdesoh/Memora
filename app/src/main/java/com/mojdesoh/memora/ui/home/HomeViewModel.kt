package com.mojdesoh.memora.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mojdesoh.memora.data.WordSetSummary
import com.mojdesoh.memora.data.tickerFlow
import com.mojdesoh.memora.repository.MemoraRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

private const val DUE_CHECK_INTERVAL_MS = 30_000L

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(repository: MemoraRepository) : ViewModel() {

    val summaries: StateFlow<List<WordSetSummary>> =
        tickerFlow(DUE_CHECK_INTERVAL_MS)
            .flatMapLatest { repository.wordSetSummaries(now = System.currentTimeMillis()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
