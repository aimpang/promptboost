package com.promptboost.data.repository

import com.promptboost.data.local.dao.PromptDao
import com.promptboost.data.local.entity.PromptEntity
import com.promptboost.data.remote.BoostPromptResponse
import com.promptboost.data.remote.CloudFunctionService
import com.promptboost.domain.repository.PromptRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromptRepositoryImpl @Inject constructor(
    private val cloudFunctionService: CloudFunctionService,
    private val promptDao: PromptDao
) : PromptRepository {

    override fun getHistory(): Flow<List<PromptEntity>> {
        return promptDao.getAllPrompts()
    }

    override suspend fun boostPrompt(rawPrompt: String): Result<BoostPromptResponse> {
        return try {
            val response = cloudFunctionService.boostPrompt(rawPrompt)

            val entity = PromptEntity(
                id = UUID.randomUUID().toString(),
                originalPrompt = rawPrompt,
                boostedPrompt = response.boostedPrompt,
                createdAt = System.currentTimeMillis()
            )
            promptDao.insertPrompt(entity)

            Result.success(
                BoostPromptResponse(
                    boostedPrompt = response.boostedPrompt,
                    remainingUsage = response.remainingUsage
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun savePrompt(entity: PromptEntity) {
        promptDao.insertPrompt(entity)
    }

    override suspend fun toggleSaved(promptId: String) {
        val entity = promptDao.getPromptById(promptId) ?: return
        promptDao.updatePrompt(entity.copy(isSaved = !entity.isSaved))
    }

    override suspend fun deletePrompt(entity: PromptEntity) {
        promptDao.deletePrompt(entity)
    }

    override suspend fun getPromptById(id: String): PromptEntity? {
        return promptDao.getPromptById(id)
    }
}
