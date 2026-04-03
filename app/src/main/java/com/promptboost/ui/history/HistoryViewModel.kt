package com.promptboost.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.promptboost.data.local.entity.PromptEntity
import com.promptboost.domain.repository.PromptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val promptRepository: PromptRepository
) : ViewModel() {

    val prompts: StateFlow<List<PromptEntity>> = promptRepository.getHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onDelete(entity: PromptEntity) {
        viewModelScope.launch {
            promptRepository.deletePrompt(entity)
        }
    }
}
