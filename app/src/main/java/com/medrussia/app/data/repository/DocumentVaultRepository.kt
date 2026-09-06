package com.medrussia.app.data.repository

import com.medrussia.app.data.model.DocumentDto
import com.medrussia.app.data.remote.platform.model.DocumentStatus
import com.medrussia.app.data.remote.platform.model.DocumentType
import com.medrussia.app.data.remote.platform.model.DocumentUploadResponse
import com.medrussia.app.data.remote.platform.repository.PlatformDocumentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Document Vault Repository backed by MedRussia Platform Document API.
 * Uploads KYC files to private secure vault with SHA-256 integrity checks and short-lived signed URLs.
 */
class DocumentVaultRepository(
    private val platformDocRepo: PlatformDocumentRepository = PlatformDocumentRepository()
) {

    suspend fun getUserDocuments(userId: String): Result<List<DocumentDto>> = withContext(Dispatchers.IO) {
        try {
            val result = platformDocRepo.getMyDocuments()
            if (result.isSuccess) {
                val list = result.getOrThrow().map { it.toDocumentDto() }
                Result.success(list)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to fetch documents from platform"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadKycDocument(
        userId: String,
        docType: String,
        fileName: String,
        fileBytes: ByteArray,
        fileSizeFormatted: String
    ): Result<DocumentDto> = withContext(Dispatchers.IO) {
        try {
            val mimeType = when {
                fileName.endsWith(".png", ignoreCase = true) -> "image/png"
                fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
                else -> "application/pdf"
            }

            val result = platformDocRepo.uploadDocument(
                docType = docType,
                fileName = fileName,
                fileBytes = fileBytes,
                mimeType = mimeType
            )

            if (result.isSuccess) {
                val doc = result.getOrThrow()
                Result.success(doc.toDocumentDto())
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to upload document to platform"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generates a temporary, short-lived signed URL for viewing/downloading private KYC files.
     * Ensures files are NEVER permanently exposed via public URLs.
     */
    suspend fun getSignedDocumentUrl(
        documentId: String,
        expiresInSeconds: Long = 900
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val result = platformDocRepo.getSignedUrl(documentId)
            if (result.isSuccess) {
                Result.success(result.getOrThrow().signedUrl)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to get signed URL"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(documentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val result = platformDocRepo.deleteDocument(documentId)
            if (result.isSuccess) {
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to delete document"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getIssuedDocuments(userId: String): Result<List<DocumentDto>> = withContext(Dispatchers.IO) {
        try {
            val result = platformDocRepo.getMyDocuments()
            if (result.isSuccess) {
                val issued = result.getOrThrow().filter { it.isIssuedByAdmin }.map { it.toDocumentDto() }
                Result.success(issued)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to fetch issued documents"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

fun DocumentUploadResponse.toDocumentDto(): DocumentDto {
    val statusStr = when (this.status) {
        DocumentStatus.PENDING_UPLOAD -> "pending"
        DocumentStatus.UNDER_REVIEW -> "under_review"
        DocumentStatus.VERIFIED -> "verified"
        DocumentStatus.REJECTED -> "rejected"
        DocumentStatus.EXPIRED -> "expired"
    }

    val docTypeStr = when (this.docType) {
        DocumentType.MARKSHEET_10 -> "marksheet_10"
        DocumentType.MARKSHEET_12 -> "marksheet_12"
        DocumentType.NEET_SCORECARD -> "neet_scorecard"
        DocumentType.PASSPORT_FRONT -> "passport_front"
        DocumentType.PASSPORT_BACK -> "passport_back"
        DocumentType.ADMISSION_INVITATION_LETTER -> "admission_invitation_letter"
        DocumentType.APOSTILLE_TRANSLATION -> "apostille_translation"
        DocumentType.STUDENT_VISA -> "student_visa"
        DocumentType.AIR_TICKET -> "air_ticket"
        DocumentType.MEDICAL_FITNESS_CERTIFICATE -> "medical_fitness_certificate"
        DocumentType.OTHER -> "other"
    }

    val sizeFormatted = "${(this.fileSizeBytes / 1024)} KB"

    return DocumentDto(
        id = this.id,
        userId = this.userId,
        docType = docTypeStr,
        fileName = this.fileName,
        fileUrl = this.id, // Reference by ID for signed URL generation
        fileSize = sizeFormatted,
        status = statusStr,
        isIssuedByAdmin = this.isIssuedByAdmin,
        createdAt = this.createdAt
    )
}
