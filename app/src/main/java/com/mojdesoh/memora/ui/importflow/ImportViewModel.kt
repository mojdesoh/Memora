package com.mojdesoh.memora.ui.importflow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mojdesoh.memora.data.ImportParser
import com.mojdesoh.memora.repository.MemoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ImportUiState(
    val parsedPairs: List<Pair<String, String>> = emptyList(),
    val skippedLines: Int = 0,
    val hasFile: Boolean = false
)

class ImportViewModel(private val repository: MemoraRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState

    fun onFileParsed(text: String) {
        val result = ImportParser.parse(text)
        _uiState.value = ImportUiState(
            parsedPairs = result.pairs,
            skippedLines = result.skippedLines,
            hasFile = true
        )
    }

    fun createNewWordSet(name: String, onDone: (Long) -> Unit) {
        val pairs = _uiState.value.parsedPairs
        viewModelScope.launch {
            val id = repository.createWordSetWithCards(name, pairs)
            onDone(id)
        }
    }
}
