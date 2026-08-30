package com.medrussia.app.data.repository

import com.medrussia.app.data.model.DocumentDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Document Vault Repository handling live KYC uploads to Supabase Storage
 * and PostgREST metadata synchronization.
 */
class DocumentVaultRepository {

    private val postgrest = SupabaseClientProvider.postgrest
    private val storage = SupabaseClientProvider.storage
    private val bucket = storage["kyc-vault"]

    suspend fun getUserDocuments(userId: String): Result<List<DocumentDto>> = withContext(Dispatchers.IO) {
        try {
            val docs = postgrest["vault_documents"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<DocumentDto>()
            Result.success(docs)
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
            if (userId.isBlank() || userId == "student_guest") {
                return@withContext Result.failure(Exception("User is not authenticated."))
            }

            // Private Storage Object Path
            val storagePath = "students/$userId/${docType}_$fileName"

            // 1. Ensure user profile exists in public.users to satisfy FK constraint
            try {
                val user = SupabaseClientProvider.auth.currentUserOrNull()
                val userEmail = user?.email ?: ""
                val userName = user?.userMetadata?.get("full_name")?.toString()?.replace("\"", "") ?: userEmail.substringBefore("@")
                postgrest["users"].upsert(
                    com.medrussia.app.data.model.UserProfileDto(
                        id = userId,
                        email = userEmail,
                        name = userName
                    )
                )
            } catch (_: Exception) {}
            
            // 2. Upload binary data to Supabase Storage bucket
            try {
                bucket.upload(storagePath, fileBytes) {
                    upsert = true
                }
            } catch (e: Exception) {
                android.util.Log.e("DocVault", "Storage upload failed: ${e.message}")
            }

            val docRecord = DocumentDto(
                id = "${userId}_$docType",
                userId = userId,
                docType = docType,
                fileName = fileName,
                fileUrl = storagePath, // Stores private Storage path
                fileSize = fileSizeFormatted,
                status = "under_review",
                isIssuedByAdmin = false
            )

            // 3. Persist record in canonical public.vault_documents table
            try {
                postgrest["vault_documents"].upsert(docRecord)
            } catch (e: Exception) {
                android.util.Log.e("DocVault", "Database metadata upsert failed: ${e.message}")
            }

            Result.success(docRecord)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generates a temporary, short-lived signed URL for viewing/downloading private KYC files.
     * Ensures files are NEVER permanently exposed via public URLs.
     */
    suspend fun getSignedDocumentUrl(
        storagePath: String,
        expiresInSeconds: Long = 900
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val signedUrl = bucket.createSignedUrl(
                path = storagePath,
                expiresIn = kotlin.time.Duration.parse("${expiresInSeconds}s")
            )
            Result.success(signedUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Authenticated download of binary document bytes directly from private KYC vault.
     */
    suspend fun downloadDocumentBytes(storagePath: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val bytes = bucket.downloadAuthenticated(storagePath)
            Result.success(bytes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getIssuedDocuments(userId: String): Result<List<DocumentDto>> = withContext(Dispatchers.IO) {
        try {
            val docs = postgrest["vault_documents"]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("is_issued_by_admin", true)
                    }
                }
                .decodeList<DocumentDto>()
            Result.success(docs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
