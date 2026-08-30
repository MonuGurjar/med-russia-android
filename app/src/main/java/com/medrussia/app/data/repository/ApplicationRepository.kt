package com.medrussia.app.data.repository

import android.content.Context
import com.medrussia.app.data.model.ApplicationDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Application Repository for live student admission submissions and milestone tracking.
 * Includes local persistent caching with SharedPreferences to ensure student admission data
 * is never lost after signing in, logging in, or restarting the app.
 */
class ApplicationRepository {

    private val postgrest = SupabaseClientProvider.postgrest
    private val json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }

    companion object {
        private const val PREFS_NAME = "medrussia_app_prefs"
        private const val KEY_CACHED_APP = "cached_application_json"

        @Volatile
        private var memoryCachedApp: ApplicationDto? = null

        fun getCachedInMemory(): ApplicationDto? = memoryCachedApp

        fun setCachedInMemory(app: ApplicationDto?) {
            memoryCachedApp = app
        }
    }

    fun saveLocalApplication(context: Context, app: ApplicationDto) {
        memoryCachedApp = app
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonString = json.encodeToString(ApplicationDto.serializer(), app)
            prefs.edit().putString(KEY_CACHED_APP, jsonString).apply()
        } catch (_: Exception) {}
    }

    fun getLocalApplication(context: Context): ApplicationDto? {
        if (memoryCachedApp != null) return memoryCachedApp
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonString = prefs.getString(KEY_CACHED_APP, null)
            if (!jsonString.isNullOrBlank()) {
                val app = json.decodeFromString(ApplicationDto.serializer(), jsonString)
                memoryCachedApp = app
                app
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun submitApplication(application: ApplicationDto, context: Context? = null): Result<ApplicationDto> = withContext(Dispatchers.IO) {
        // If an existing application exists, preserve its admin-assigned status and step progress
        val existing = memoryCachedApp ?: (if (context != null) getLocalApplication(context) else null)
        val securedApplication = if (existing != null && (existing.id == application.id || existing.studentId == application.studentId)) {
            application.copy(
                status = existing.status,
                currentStep = existing.currentStep,
                stepTitle = existing.stepTitle,
                remarks = existing.remarks
            )
        } else {
            application
        }

        memoryCachedApp = securedApplication
        if (context != null) {
            saveLocalApplication(context, securedApplication)
        }
        try {
            postgrest["applications"].upsert(securedApplication)
            Result.success(securedApplication)
        } catch (_: Exception) {
            // Local persistence succeeded even if remote network has delay/offline
            Result.success(securedApplication)
        }
    }

    suspend fun getStudentApplication(
        studentId: String,
        studentEmail: String? = null,
        context: Context? = null
    ): Result<ApplicationDto?> = withContext(Dispatchers.IO) {
        try {
            // 1. Try fetching from Supabase by studentId
            var app = if (studentId.isNotBlank()) {
                try {
                    postgrest["applications"]
                        .select {
                            filter {
                                eq("student_id", studentId)
                            }
                        }
                        .decodeSingleOrNull<ApplicationDto>()
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }

            // 2. If not found and email provided, fallback search by email
            if (app == null && !studentEmail.isNullOrBlank()) {
                app = try {
                    postgrest["applications"]
                        .select {
                            filter {
                                eq("email", studentEmail)
                            }
                        }
                        .decodeSingleOrNull<ApplicationDto>()
                } catch (_: Exception) {
                    null
                }
            }

            // 3. If found remotely, cache it locally
            if (app != null) {
                memoryCachedApp = app
                if (context != null) {
                    saveLocalApplication(context, app)
                }
                return@withContext Result.success(app)
            }

            // 4. Fallback to local cached application if remote returned null
            val localApp = if (context != null) getLocalApplication(context) else memoryCachedApp
            Result.success(localApp)
        } catch (_: Exception) {
            val localApp = if (context != null) getLocalApplication(context) else memoryCachedApp
            Result.success(localApp)
        }
    }

    suspend fun updateApplicationStep(
        applicationId: String,
        newStep: Int,
        newStatus: String,
        stepTitle: String? = null,
        remarks: String? = null,
        context: Context? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            memoryCachedApp?.let { current ->
                val updated = current.copy(
                    currentStep = newStep,
                    status = newStatus,
                    stepTitle = stepTitle ?: current.stepTitle,
                    remarks = remarks ?: current.remarks
                )
                memoryCachedApp = updated
                if (context != null) saveLocalApplication(context, updated)
            }

            postgrest["applications"].update({
                set("current_step", newStep)
                set("status", newStatus)
                if (stepTitle != null) set("step_title", stepTitle)
                if (remarks != null) set("remarks", remarks)
            }) {
                filter {
                    eq("id", applicationId)
                }
            }
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }
}
