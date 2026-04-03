package com.promptboost.ui.output

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.promptboost.domain.repository.PromptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OutputUiState(
    val originalPrompt: String = "",
    val boostedPrompt: String = "",
    val isSaved: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class OutputViewModel @Inject constructor(
    private val promptRepository: PromptRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val promptId: String = savedStateHandle["promptId"] ?: ""

    private val _uiState = MutableStateFlow(OutputUiState())
    val uiState: StateFlow<OutputUiState> = _uiState.asStateFlow()

    init {
        loadPrompt()
    }

    private fun loadPrompt() {
        viewModelScope.launch {
            val entity = promptRepository.getPromptById(promptId)
            if (entity != null) {
                _uiState.update {
                    it.copy(
                        originalPrompt = entity.originalPrompt,
                        boostedPrompt = entity.boostedPrompt,
                        isSaved = entity.isSaved,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleSaved() {
        viewModelScope.launch {
            promptRepository.toggleSaved(promptId)
            _uiState.update { it.copy(isSaved = !it.isSaved) }
        }
    }
}
