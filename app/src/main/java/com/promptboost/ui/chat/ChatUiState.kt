package com.promptboost.ui.chat

import com.promptboost.domain.model.ChatMessage

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val remainingUsage: Int? = null,
    val error: String? = null
)
