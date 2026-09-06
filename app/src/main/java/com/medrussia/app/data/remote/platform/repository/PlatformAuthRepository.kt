package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.LoginRequest
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.PasswordResetConfirm
import com.medrussia.app.data.remote.platform.model.PasswordResetRequest
import com.medrussia.app.data.remote.platform.model.RegisterRequest
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.TokenResponse
import com.medrussia.app.data.remote.platform.model.UserProfileResponse
import com.medrussia.app.data.remote.platform.model.UserUpdateRequest
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer

/**
 * Dedicated Repository for MedRussia Platform Authentication & User Profiles.
 */
class PlatformAuthRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun register(request: RegisterRequest): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/auth/register",
                body = request,
                requestSerializer = RegisterRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(identifier: String, password: String): Result<TokenResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/auth/login",
                body = LoginRequest(identifier = identifier, password = password),
                requestSerializer = LoginRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(TokenResponse.serializer()),
                requiresAuth = false
            )
            client.tokenManager.saveTokens(response)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): Result<UserProfileResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/users/me",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(UserProfileResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCurrentUser(request: UserUpdateRequest): Result<UserProfileResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Put,
                path = "/api/v1/users/me",
                body = request,
                requestSerializer = UserUpdateRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(UserProfileResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/auth/logout",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = true
            )
            client.tokenManager.clearTokens()
            Result.success(Unit)
        } catch (e: Exception) {
            client.tokenManager.clearTokens()
            Result.failure(e)
        }
    }

    suspend fun requestPasswordReset(email: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/auth/password-reset/request",
                body = PasswordResetRequest(email = email),
                requestSerializer = PasswordResetRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmPasswordReset(token: String, newPassword: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/auth/password-reset/confirm",
                body = PasswordResetConfirm(token = token, newPassword = newPassword),
                requestSerializer = PasswordResetConfirm.serializer(),
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
