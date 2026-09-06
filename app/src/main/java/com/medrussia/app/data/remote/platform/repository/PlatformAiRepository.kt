package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.AICounselorRequest
import com.medrussia.app.data.remote.platform.model.AICounselorResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod

/**
 * Dedicated Repository for Grounded AI Admissions Counselor on MedRussia Platform.
 */
class PlatformAiRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun askCounselor(
        prompt: String,
        chatHistory: List<Map<String, String>>? = null,
        targetUniversityId: String? = null
    ): Result<AICounselorResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/ai/counselor",
                body = AICounselorRequest(
                    prompt = prompt,
                    chatHistory = chatHistory,
                    targetUniversityId = targetUniversityId
                ),
                requestSerializer = AICounselorRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(AICounselorResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
