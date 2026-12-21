package com.mojdesoh.memora.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mojdesoh.memora.repository.MemoraRepository

class MemoraViewModelFactory(
    private val repository: MemoraRepository,
    private val create: (MemoraRepository) -> ViewModel
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = create(repository) as T
}
