package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.AdminStatsResponse
import com.medrussia.app.data.remote.platform.model.ApplicationResponse
import com.medrussia.app.data.remote.platform.model.DocumentUploadResponse
import com.medrussia.app.data.remote.platform.model.PaginatedData
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.StageTransitionDto
import com.medrussia.app.data.remote.platform.model.VerifyDocumentDto
import io.ktor.http.HttpMethod

/**
 * Dedicated Repository for Admin Operations Desk & Staff Actions on MedRussia Platform.
 */
class PlatformAdminRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun getStats(): Result<AdminStatsResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/admin/stats",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(AdminStatsResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listApplications(
        stage: String? = null,
        universityId: String? = null,
        page: Int = 1,
        pageSize: Int = 20
    ): Result<PaginatedData<ApplicationResponse>> {
        return try {
            val query = buildString {
                append("page=$page&page_size=$pageSize")
                if (!stage.isNullOrBlank()) append("&stage=$stage")
                if (!universityId.isNullOrBlank()) append("&university_id=$universityId")
            }
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/admin/applications?$query",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    PaginatedData.serializer(ApplicationResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun transitionApplicationStage(
        applicationId: String,
        dto: StageTransitionDto
    ): Result<ApplicationResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/admin/applications/$applicationId/stage",
                body = dto,
                requestSerializer = StageTransitionDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(ApplicationResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyDocument(
        documentId: String,
        dto: VerifyDocumentDto
    ): Result<DocumentUploadResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/admin/documents/$documentId/verify",
                body = dto,
                requestSerializer = VerifyDocumentDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(DocumentUploadResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
