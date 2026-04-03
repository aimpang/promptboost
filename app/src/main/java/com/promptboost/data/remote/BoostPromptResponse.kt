package com.promptboost.data.remote

data class BoostPromptResponse(
    val boostedPrompt: String,
    val remainingUsage: Int
)
