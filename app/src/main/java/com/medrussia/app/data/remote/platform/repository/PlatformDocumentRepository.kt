package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.DocumentUploadResponse
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.SignedUrlResponse
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer

/**
 * Dedicated Repository for KYC Vault & Document Management on MedRussia Platform.
 */
class PlatformDocumentRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun getMyDocuments(): Result<List<DocumentUploadResponse>> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/documents",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    ListSerializer(DocumentUploadResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadDocument(
        docType: String,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String,
        applicationId: String? = null
    ): Result<DocumentUploadResponse> {
        return try {
            val response = client.uploadFile(
                path = "/api/v1/documents/upload",
                docType = docType,
                fileName = fileName,
                fileBytes = fileBytes,
                mimeType = mimeType,
                applicationId = applicationId,
                responseSerializer = ResponseEnvelope.serializer(DocumentUploadResponse.serializer())
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSignedUrl(documentId: String): Result<SignedUrlResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/documents/$documentId/signed-url",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(SignedUrlResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(documentId: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Delete,
                path = "/api/v1/documents/$documentId",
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
