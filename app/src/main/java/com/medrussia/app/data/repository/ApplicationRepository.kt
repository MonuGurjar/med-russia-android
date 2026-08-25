package com.medrussia.app.data.repository

import com.medrussia.app.data.model.ApplicationDto
import com.medrussia.app.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Application Repository for live student admission submissions and milestone tracking.
 */
class ApplicationRepository {

    private val postgrest = SupabaseClientProvider.postgrest

    suspend fun submitApplication(application: ApplicationDto): Result<ApplicationDto> = withContext(Dispatchers.IO) {
        try {
            postgrest["applications"].upsert(application)
            Result.success(application)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStudentApplication(studentId: String): Result<ApplicationDto?> = withContext(Dispatchers.IO) {
        try {
            val app = postgrest["applications"]
                .select {
                    filter {
                        eq("student_id", studentId)
                    }
                }
                .decodeSingleOrNull<ApplicationDto>()
            Result.success(app)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStep(
        applicationId: String,
        newStep: Int,
        newStatus: String,
        stepTitle: String? = null,
        remarks: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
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
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
