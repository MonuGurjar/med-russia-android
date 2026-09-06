package com.medrussia.app.data.repository

import android.content.Context
import com.medrussia.app.data.model.ApplicationDto
import com.medrussia.app.data.remote.platform.model.ApplicationCreateDto
import com.medrussia.app.data.remote.platform.model.ApplicationResponse
import com.medrussia.app.data.remote.platform.model.ApplicationStage
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.repository.PlatformApplicationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Authoritative Application Repository for live student admission submissions and milestone tracking
 * backed by MedRussia Platform API.
 */
class ApplicationRepository(
    private val platformAppRepo: PlatformApplicationRepository = PlatformApplicationRepository()
) {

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
        try {
            val pcbNum = application.pcbPercentage.replace("%", "").toDoubleOrNull() ?: 60.0
            val neetNum = application.neetScore.toIntOrNull()

            val createDto = ApplicationCreateDto(
                universityId = application.selectedUniversityId,
                studentName = application.studentName.ifBlank { "Candidate" },
                dob = if (application.dob.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) application.dob else "2007-08-15",
                gender = application.gender.ifBlank { "male" }.lowercase(),
                phone = application.phone.ifBlank { "+919876543210" },
                whatsapp = application.whatsapp.takeIf { !it.isNullOrBlank() },
                email = application.email.ifBlank { "student@medrussia.app" },
                guardianName = application.guardianName.ifBlank { "Parent / Guardian" },
                guardianPhone = application.guardianPhone.ifBlank { "+919876543210" },
                cityState = application.cityState.ifBlank { "New Delhi, Delhi" },
                board12th = application.board12th.ifBlank { "CBSE" },
                physicsMarks = pcbNum,
                chemistryMarks = pcbNum,
                biologyMarks = pcbNum,
                neetStatus = application.neetStatus.ifBlank { "qualified" },
                neetScore = neetNum,
                category = application.category.lowercase().let { 
                    if (it.contains("obc") || it.contains("sc") || it.contains("st")) "sc_st_obc" else "general" 
                },
                intakeBatch = application.intakeBatch.ifBlank { "September 2026 Batch" },
                hostelRoomType = application.hostelSharing.ifBlank { "2_sharing" },
                indianMessOpted = application.indianMess
            )

            val result = platformAppRepo.createApplication(createDto)
            if (result.isSuccess) {
                val appResponse = result.getOrThrow()
                val mappedDto = appResponse.toApplicationDto()
                memoryCachedApp = mappedDto
                if (context != null) {
                    saveLocalApplication(context, mappedDto)
                }
                Result.success(mappedDto)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to submit application dossier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStudentApplication(
        studentId: String,
        studentEmail: String? = null,
        context: Context? = null
    ): Result<ApplicationDto?> = withContext(Dispatchers.IO) {
        try {
            val result = platformAppRepo.getMyDossier()
            if (result.isSuccess) {
                val appResponse = result.getOrThrow()
                val mappedDto = appResponse?.toApplicationDto()
                memoryCachedApp = mappedDto
                if (context != null && mappedDto != null) {
                    saveLocalApplication(context, mappedDto)
                }
                Result.success(mappedDto)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Failed to fetch student admission dossier"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun withdrawApplication(applicationId: String): Result<MessageResponse> = withContext(Dispatchers.IO) {
        platformAppRepo.withdrawApplication(applicationId)
    }
}

fun ApplicationResponse.toApplicationDto(): ApplicationDto {
    val statusText = when (this.currentStage) {
        ApplicationStage.DRAFT -> "Draft in Progress"
        ApplicationStage.APPLIED -> "Submitted & Under Review"
        ApplicationStage.UNDER_REVIEW -> "Under Academic Review"
        ApplicationStage.DOCUMENTS_PENDING -> "Documents Pending Verification"
        ApplicationStage.DOCUMENTS_VERIFIED -> "Documents Verified"
        ApplicationStage.APOSTILLE_IN_PROGRESS -> "MEA Apostille & Translation in Progress"
        ApplicationStage.INVITATION_APPLIED -> "Ministry Invitation Applied"
        ApplicationStage.INVITATION_ISSUED -> "Ministry Invitation Letter Issued"
        ApplicationStage.VISA_IN_PROGRESS -> "Embassy Visa in Processing"
        ApplicationStage.VISA_STAMPED -> "Russian Student Visa Issued"
        ApplicationStage.ARRIVED_AND_ENROLLED -> "Arrived & Successfully Enrolled"
        ApplicationStage.WITHDRAWN -> "Application Withdrawn"
        ApplicationStage.REJECTED -> "Application Rejected"
    }

    return ApplicationDto(
        id = this.dossierNumber.ifBlank { this.id },
        studentId = this.userId,
        studentName = this.studentName,
        email = this.email,
        phone = this.phone,
        selectedUniversityId = this.universityId,
        category = this.category,
        pcbPercentage = "${this.pcbPercentage}%",
        neetStatus = this.neetStatus,
        neetScore = this.neetScore?.toString() ?: "",
        currentStep = this.currentStepNumber,
        status = statusText,
        stepTitle = statusText,
        remarks = this.adminRemarks,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}
