package com.promptboost.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.functions.FirebaseFunctionsException
import com.promptboost.domain.model.ChatMessage
import com.promptboost.domain.repository.PromptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val promptRepository: PromptRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun onSendPrompt() {
        val rawPrompt = _uiState.value.inputText.trim()
        if (rawPrompt.isBlank()) return

        val userMessage = ChatMessage(
            content = rawPrompt,
            isUser = true
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage,
                inputText = "",
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            promptRepository.boostPrompt(rawPrompt)
                .onSuccess { response ->
                    val promptId = UUID.randomUUID().toString()
                    val botMessage = ChatMessage(
                        content = response.boostedPrompt,
                        isUser = false,
                        associatedPromptId = promptId
                    )
                    _uiState.update {
                        it.copy(
                            messages = it.messages + botMessage,
                            isLoading = false,
                            remainingUsage = response.remainingUsage
                        )
                    }
                }
                .onFailure { e ->
                    val errorMessage = when {
                        e is FirebaseFunctionsException &&
                            e.code == FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED ->
                            "Daily limit reached! Upgrade to Pro for unlimited boosts."
                        e is FirebaseFunctionsException &&
                            e.code == FirebaseFunctionsException.Code.UNAUTHENTICATED ->
                            "Please sign in again."
                        else -> "Something went wrong. Please try again."
                    }
                    _uiState.update {
                        it.copy(isLoading = false, error = errorMessage)
                    }
                }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
