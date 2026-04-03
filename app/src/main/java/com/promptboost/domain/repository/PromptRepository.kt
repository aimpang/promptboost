package com.promptboost.domain.repository

import com.promptboost.data.local.entity.PromptEntity
import com.promptboost.data.remote.BoostPromptResponse
import kotlinx.coroutines.flow.Flow

interface PromptRepository {
    fun getHistory(): Flow<List<PromptEntity>>
    suspend fun boostPrompt(rawPrompt: String): Result<BoostPromptResponse>
    suspend fun savePrompt(entity: PromptEntity)
    suspend fun toggleSaved(promptId: String)
    suspend fun deletePrompt(entity: PromptEntity)
    suspend fun getPromptById(id: String): PromptEntity?
}
