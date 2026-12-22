package com.mojdesoh.memora.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mojdesoh.memora.data.ImportParser
import com.mojdesoh.memora.repository.MemoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditWordSetUiState(
    val name: String = "",
    val parsedPairs: List<Pair<String, String>> = emptyList(),
    val skippedLines: Int = 0,
    val hasFile: Boolean = false
)

class EditWordSetViewModel(
    private val repository: MemoraRepository,
    private val wordSetId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditWordSetUiState())
    val uiState: StateFlow<EditWordSetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getWordSet(wordSetId)?.let { wordSet ->
                _uiState.value = _uiState.value.copy(name = wordSet.name)
            }
        }
    }

    fun onFileParsed(text: String) {
        val result = ImportParser.parse(text)
        _uiState.value = _uiState.value.copy(
            parsedPairs = result.pairs,
            skippedLines = result.skippedLines,
            hasFile = true
        )
    }

    fun addParsedWords() {
        val pairs = _uiState.value.parsedPairs
        if (pairs.isEmpty()) return
        viewModelScope.launch {
            repository.addCardsToSet(wordSetId, pairs)
            _uiState.value = _uiState.value.copy(
                parsedPairs = emptyList(),
                skippedLines = 0,
                hasFile = false
            )
        }
    }

    fun rename(newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameWordSet(wordSetId, newName)
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteWordSet(wordSetId)
            onDone()
        }
    }
}
