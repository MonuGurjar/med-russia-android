package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

import com.medrussia.app.data.util.AppErrorMessages

sealed class SignUpResult {
    data class Success(val profile: UserProfileDto) : SignUpResult()
    data class RequiresEmailVerification(val email: String) : SignUpResult()
}

/**
 * Authentication Repository handling student signup, login,
 * session token caching, and live user profile synchronization via Supabase Auth.
 */
class AuthRepository {

    private val auth = SupabaseClientProvider.auth
    private val postgrest = SupabaseClientProvider.postgrest

    val sessionStatus: Flow<Boolean> = auth.sessionStatus.map { status ->
        status is SessionStatus.Authenticated
    }

    suspend fun login(emailOrUsername: String, passwordText: String): Result<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val cleanInput = emailOrUsername.trim()
            val targetEmail = if (cleanInput.contains("@")) {
                cleanInput.lowercase()
            } else {
                "${cleanInput.lowercase()}@medrussia.app"
            }

            // 1. Authenticate directly with Supabase Auth
            auth.signInWith(Email) {
                email = targetEmail
                password = passwordText
            }

            val userId = auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("Failed to retrieve authenticated user ID.")

            val userMetadataName = auth.currentUserOrNull()?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")

            // 2. Safe attempt to fetch user profile without failing if table is empty
            var profile: UserProfileDto? = null
            try {
                profile = postgrest["users"]
                    .select {
                        filter {
                            eq("id", userId)
                        }
                    }
                    .decodeSingleOrNull<UserProfileDto>()
            } catch (_: Exception) {}

            if (profile == null) {
                val newProfile = UserProfileDto(
                    id = userId,
                    email = targetEmail,
                    name = userMetadataName ?: cleanInput.substringBefore("@").replaceFirstChar { it.uppercase() }
                )
                try {
                    postgrest["users"].upsert(newProfile)
                } catch (_: Exception) {}
                profile = newProfile
            }

            Result.success(profile)
        } catch (e: Exception) {
            val rawMsg = e.message ?: ""
            val userFriendlyException = when {
                rawMsg.contains("Email not confirmed", ignoreCase = true) || rawMsg.contains("email_not_confirmed", ignoreCase = true) ->
                    Exception(AppErrorMessages.Auth.EMAIL_NOT_VERIFIED)

                rawMsg.contains("Invalid login credentials", ignoreCase = true) || 
                rawMsg.contains("User not found", ignoreCase = true) || 
                rawMsg.contains("user_not_found", ignoreCase = true) || 
                rawMsg.contains("Could not find the table", ignoreCase = true) ->
                    Exception(AppErrorMessages.Auth.INVALID_CREDENTIALS)

                rawMsg.contains("timeout", ignoreCase = true) ->
                    Exception(AppErrorMessages.Network.REQUEST_TIMEOUT)

                rawMsg.contains("network", ignoreCase = true) || rawMsg.contains("connection", ignoreCase = true) || rawMsg.contains("unreachable", ignoreCase = true) ->
                    Exception(AppErrorMessages.Network.NO_INTERNET)

                else ->
                    Exception(AppErrorMessages.Auth.INVALID_CREDENTIALS)
            }
            Result.failure(userFriendlyException)
        }
    }

    suspend fun signUp(
        fullName: String,
        emailText: String,
        phoneText: String,
        passwordText: String
    ): Result<SignUpResult> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = emailText.trim().lowercase()

            // 1. Sign up via Supabase Auth with user metadata
            auth.signUpWith(Email) {
                email = cleanEmail
                password = passwordText
                data = kotlinx.serialization.json.buildJsonObject {
                    put("full_name", fullName.trim())
                    put("phone", phoneText.trim())
                }
            }

            val session = auth.currentSessionOrNull()
            val user = auth.currentUserOrNull()
            val isConfirmed = session != null || user?.emailConfirmedAt != null || user?.confirmedAt != null

            if (user != null && isConfirmed) {
                val newProfile = UserProfileDto(
                    id = user.id,
                    email = cleanEmail,
                    name = fullName.trim(),
                    phone = phoneText.trim()
                )

                try {
                    postgrest["users"].upsert(newProfile)
                } catch (_: Exception) {}

                Result.success(SignUpResult.Success(newProfile))
            } else {
                // Email confirmation is required by Supabase
                try { auth.signOut() } catch (_: Exception) {}
                Result.success(SignUpResult.RequiresEmailVerification(cleanEmail))
            }
        } catch (e: Exception) {
            val msg = e.message ?: ""
            if (msg.contains("confirmation", ignoreCase = true) || (msg.contains("email", ignoreCase = true) && msg.contains("requires", ignoreCase = true))) {
                Result.success(SignUpResult.RequiresEmailVerification(emailText.trim()))
            } else if (msg.contains("already registered", ignoreCase = true) || msg.contains("User already registered", ignoreCase = true)) {
                Result.failure(Exception(AppErrorMessages.Registration.ACCOUNT_EXISTS))
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun getCurrentProfile(): UserProfileDto? = withContext(Dispatchers.IO) {
        try {
            val userId = auth.currentUserOrNull()?.id ?: return@withContext null
            val profile = try {
                postgrest["users"]
                    .select {
                        filter {
                            eq("id", userId)
                        }
                    }
                    .decodeSingleOrNull<UserProfileDto>()
            } catch (_: Exception) { null }

            profile ?: UserProfileDto(
                id = userId,
                email = auth.currentUserOrNull()?.email ?: "",
                name = auth.currentUserOrNull()?.userMetadata?.get("full_name")?.toString()?.replace("\"", "") ?: "Student"
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateProfile(profile: UserProfileDto): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postgrest["users"].upsert(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            auth.signOut()
        } catch (_: Exception) {}
    }

    suspend fun handleAuthDeepLink(uriString: String): Result<UserProfileDto?> = withContext(Dispatchers.IO) {
        try {
            val fragment = if (uriString.contains("#")) uriString.substringAfter("#") else ""
            val query = if (uriString.contains("?")) uriString.substringAfter("?").substringBefore("#") else ""

            val allParams = (fragment.split("&") + query.split("&"))
                .filter { it.contains("=") }
                .associate {
                    val parts = it.split("=")
                    parts[0] to java.net.URLDecoder.decode(parts.getOrElse(1) { "" }, "UTF-8")
                }

            val accessToken = allParams["access_token"]
            val refreshToken = allParams["refresh_token"]

            if (!accessToken.isNullOrBlank()) {
                try {
                    auth.importAuthToken(accessToken, refreshToken ?: "", autoRefresh = true)
                } catch (_: Exception) {
                    try {
                        auth.retrieveUser(accessToken)
                    } catch (_: Exception) {}
                }
                val profile = getCurrentProfile()
                return@withContext Result.success(profile)
            }

            Result.success(null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUserId(): String? = auth.currentUserOrNull()?.id

    fun getCurrentEmail(): String? = auth.currentUserOrNull()?.email

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val storagePath = "students/$userId/avatar.jpg"
            val bucket = SupabaseClientProvider.storage["kyc-vault"]
            bucket.upload(storagePath, imageBytes) {
                upsert = true
            }
            val docRecord = com.medrussia.app.data.model.DocumentDto(
                id = "${userId}_avatar",
                userId = userId,
                docType = "avatar",
                fileName = "profile_avatar.jpg",
                fileUrl = storagePath,
                fileSize = "${(imageBytes.size / 1024).coerceAtLeast(1)} KB",
                status = "verified",
                isIssuedByAdmin = false
            )
            try {
                postgrest["vault_documents"].upsert(docRecord)
            } catch (_: Exception) {}
            Result.success(storagePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncAvatarFromCloud(userId: String, localFile: java.io.File): Boolean = withContext(Dispatchers.IO) {
        try {
            val storagePath = "students/$userId/avatar.jpg"
            val bucket = SupabaseClientProvider.storage["kyc-vault"]
            val bytes = bucket.downloadAuthenticated(storagePath)
            if (bytes.isNotEmpty()) {
                localFile.parentFile?.mkdirs()
                localFile.outputStream().use { it.write(bytes) }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
