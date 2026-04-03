package com.promptboost.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prompts")
data class PromptEntity(
    @PrimaryKey val id: String,
    val originalPrompt: String,
    val boostedPrompt: String,
    val createdAt: Long,
    val isSaved: Boolean = false
)
