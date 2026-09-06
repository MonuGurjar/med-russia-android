package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.ApplicationCreateDto
import com.medrussia.app.data.remote.platform.model.ApplicationResponse
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod

/**
 * Dedicated Repository for Application Dossiers & Milestones on MedRussia Platform.
 */
class PlatformApplicationRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun createApplication(dto: ApplicationCreateDto): Result<ApplicationResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/applications",
                body = dto,
                requestSerializer = ApplicationCreateDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(ApplicationResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyDossier(): Result<ApplicationResponse?> {
        return try {
            val response = client.executeNullable(
                method = HttpMethod.Get,
                path = "/api/v1/applications/my-dossier",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(ApplicationResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getApplicationById(id: String): Result<ApplicationResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/applications/$id",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(ApplicationResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun withdrawApplication(id: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/applications/$id/withdraw",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
