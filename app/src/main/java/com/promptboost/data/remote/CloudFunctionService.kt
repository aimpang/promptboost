package com.promptboost.data.remote

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudFunctionService @Inject constructor(
    private val functions: FirebaseFunctions
) {
    suspend fun boostPrompt(prompt: String): BoostPromptResponse {
        val data = hashMapOf("prompt" to prompt)
        val result = functions.getHttpsCallable("boostPrompt").call(data).await()

        @Suppress("UNCHECKED_CAST")
        val map = result.data as Map<String, Any>
        return BoostPromptResponse(
            boostedPrompt = map["boostedPrompt"] as String,
            remainingUsage = (map["remainingUsage"] as Number).toInt()
        )
    }
}
