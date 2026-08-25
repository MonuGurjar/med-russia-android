package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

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
                    Exception("Please verify your email first. A verification link was sent to your inbox.")

                rawMsg.contains("Invalid login credentials", ignoreCase = true) ->
                    Exception("Incorrect email or password. Please verify your details or create an account.")

                rawMsg.contains("User not found", ignoreCase = true) || rawMsg.contains("user_not_found", ignoreCase = true) ->
                    Exception("Account does not exist with this email. Please sign up to create a new account.")

                rawMsg.contains("Could not find the table", ignoreCase = true) ->
                    Exception("Incorrect email or password. Please verify your login credentials.")

                rawMsg.contains("network", ignoreCase = true) || rawMsg.contains("timeout", ignoreCase = true) || rawMsg.contains("connection", ignoreCase = true) ->
                    Exception("Unable to connect to server. Please check your internet connection and try again.")

                else ->
                    Exception("Login failed. Please verify your email and password.")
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

            // 1. Sign up via Supabase Auth
            auth.signUpWith(Email) {
                email = cleanEmail
                password = passwordText
            }

            val session = auth.currentSessionOrNull()
            val user = auth.currentUserOrNull()
            val isConfirmed = (user?.emailConfirmedAt != null || user?.confirmedAt != null) && session != null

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
                Result.failure(Exception("This email is already registered. Please log in instead."))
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
}
