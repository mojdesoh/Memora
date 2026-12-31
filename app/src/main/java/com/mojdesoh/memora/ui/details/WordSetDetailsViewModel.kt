package com.mojdesoh.memora.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mojdesoh.memora.data.Card
import com.mojdesoh.memora.data.WordSet
import com.mojdesoh.memora.repository.MemoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordSetDetailsViewModel(
    private val repository: MemoraRepository,
    wordSetId: Long
) : ViewModel() {

    private val _wordSet = MutableStateFlow<WordSet?>(null)
    val wordSet: StateFlow<WordSet?> = _wordSet

    private val _showFullTable = MutableStateFlow(false)
    val showFullTable: StateFlow<Boolean> = _showFullTable

    val cards: StateFlow<List<Card>> =
        repository.allCardsForWordSet(wordSetId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _wordSet.value = repository.getWordSet(wordSetId)
        }
    }

    fun toggleFullTable() {
        _showFullTable.value = !_showFullTable.value
    }
}
