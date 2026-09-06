package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import com.medrussia.app.data.remote.platform.PlatformApiException
import com.medrussia.app.data.remote.platform.TokenManager
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.RegisterRequest
import com.medrussia.app.data.remote.platform.model.UserProfileResponse
import com.medrussia.app.data.remote.platform.model.UserRole
import com.medrussia.app.data.remote.platform.model.UserUpdateRequest
import com.medrussia.app.data.remote.platform.repository.PlatformAuthRepository
import com.medrussia.app.data.util.AppErrorMessages
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed class SignUpResult {
    data class Success(val profile: UserProfileDto) : SignUpResult()
    data class RequiresEmailVerification(val email: String) : SignUpResult()
}

/**
 * Authoritative Authentication Repository backed by MedRussia Platform API.
 * Secure token lifecycle, automatic JWT refresh, and RFC 7807 problem translation.
 */
class AuthRepository(
    private val platformAuthRepo: PlatformAuthRepository = PlatformAuthRepository(),
    private val tokenManager: TokenManager = TokenManager.getInstance()
) {
    val sessionStatus: Flow<Boolean> = tokenManager.isAuthenticated

    suspend fun login(emailOrUsername: String, passwordText: String): Result<UserProfileDto> = withContext(Dispatchers.IO) {
        try {
            val cleanInput = emailOrUsername.trim()
            val loginResult = platformAuthRepo.login(identifier = cleanInput, password = passwordText)

            if (loginResult.isFailure) {
                val exception = loginResult.exceptionOrNull()
                val userFriendlyException = when (exception) {
                    is PlatformApiException.UnauthorizedException -> Exception(AppErrorMessages.Auth.INVALID_CREDENTIALS)
                    is PlatformApiException.ValidationException -> Exception(exception.problem?.detail ?: AppErrorMessages.Registration.REQUIRED_FIELD)
                    is PlatformApiException.RateLimitException -> Exception("Too many login attempts. Please wait a moment.")
                    is PlatformApiException.NetworkException -> Exception(AppErrorMessages.Network.NO_INTERNET)
                    else -> Exception(exception?.message?.takeIf { it.isNotBlank() } ?: AppErrorMessages.Auth.INVALID_CREDENTIALS)
                }
                return@withContext Result.failure(userFriendlyException)
            }

            // Fetch live user profile from Platform
            val userProfileResult = platformAuthRepo.getCurrentUser()
            val profile = userProfileResult.getOrNull()?.toUserProfileDto() ?: UserProfileDto(
                id = "usr_${System.currentTimeMillis()}",
                email = if (cleanInput.contains("@")) cleanInput else "$cleanInput@medrussia.app",
                name = cleanInput.substringBefore("@").replaceFirstChar { it.uppercase() }
            )

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(Exception(AppErrorMessages.Auth.INVALID_CREDENTIALS))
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
            val username = cleanEmail.substringBefore("@").replace(Regex("[^a-zA-Z0-9_]"), "_").lowercase()

            val registerReq = RegisterRequest(
                email = cleanEmail,
                username = if (username.length < 3) "user_${System.currentTimeMillis() % 100000}" else username,
                password = passwordText,
                fullName = fullName.trim(),
                phone = phoneText.trim().takeIf { it.isNotBlank() },
                role = UserRole.STUDENT
            )

            val registerResult = platformAuthRepo.register(registerReq)

            if (registerResult.isFailure) {
                val exception = registerResult.exceptionOrNull()
                val userFriendlyException = when (exception) {
                    is PlatformApiException.ConflictException -> Exception(AppErrorMessages.Registration.ACCOUNT_EXISTS)
                    is PlatformApiException.ValidationException -> Exception(exception.problem?.detail ?: AppErrorMessages.Registration.WEAK_PASSWORD)
                    is PlatformApiException.NetworkException -> Exception(AppErrorMessages.Network.NO_INTERNET)
                    else -> Exception(exception?.message?.takeIf { it.isNotBlank() } ?: AppErrorMessages.Registration.REGISTRATION_FAILED)
                }
                return@withContext Result.failure(userFriendlyException)
            }

            val messageResp = registerResult.getOrThrow()

            // Auto-login registered candidate to acquire access & refresh tokens
            val loginResult = platformAuthRepo.login(identifier = cleanEmail, password = passwordText)
            if (loginResult.isFailure) {
                return@withContext Result.success(
                    SignUpResult.Success(
                        UserProfileDto(
                            id = "usr_${System.currentTimeMillis()}",
                            email = cleanEmail,
                            name = fullName.trim()
                        )
                    )
                )
            }

            // Fetch live profile from Platform
            val userProfileResult = platformAuthRepo.getCurrentUser()
            val profile = userProfileResult.getOrNull()?.toUserProfileDto() ?: UserProfileDto(
                id = "usr_${System.currentTimeMillis()}",
                email = cleanEmail,
                name = fullName.trim()
            )

            Result.success(SignUpResult.Success(profile))
        } catch (e: Exception) {
            Result.failure(Exception(AppErrorMessages.Registration.REGISTRATION_FAILED))
        }
    }

    suspend fun getCurrentProfile(): UserProfileDto? = withContext(Dispatchers.IO) {
        try {
            val token = tokenManager.getAccessToken()
            if (token.isNullOrBlank()) return@withContext null

            val result = platformAuthRepo.getCurrentUser()
            result.getOrNull()?.toUserProfileDto()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateProfile(profile: UserProfileDto): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updateReq = UserUpdateRequest(
                fullName = profile.name,
                phone = profile.phone
            )
            val result = platformAuthRepo.updateCurrentUser(updateReq)
            if (result.isSuccess) {
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Profile update failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            platformAuthRepo.logout()
        } catch (_: Exception) {
            tokenManager.clearTokens()
        }
    }

    suspend fun requestPasswordReset(email: String): Result<MessageResponse> = withContext(Dispatchers.IO) {
        platformAuthRepo.requestPasswordReset(email.trim())
    }

    suspend fun handleAuthDeepLink(uriString: String): Result<UserProfileDto?> = withContext(Dispatchers.IO) {
        // Deep link handler for email confirmation or magic tokens
        getCurrentProfile()?.let { Result.success(it) } ?: Result.success(null)
    }

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val storagePath = "students/$userId/avatar.jpg"
            val bucket = SupabaseClientProvider.storage["kyc-vault"]
            bucket.upload(storagePath, imageBytes) {
                upsert = true
            }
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

fun UserProfileResponse.toUserProfileDto(): UserProfileDto = UserProfileDto(
    id = this.id,
    email = this.email,
    name = this.fullName,
    phone = this.phone,
    createdAt = this.createdAt,
    updatedAt = this.updatedAt
)
