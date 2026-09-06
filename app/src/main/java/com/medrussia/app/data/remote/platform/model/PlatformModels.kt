package com.medrussia.app.data.remote.platform.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * MedRussia Platform — Authoritative Kotlin Data Models
 * Generated from OpenAPI v3.1.0 Contract
 */

@Serializable
enum class UserRole {
    @SerialName("student") STUDENT,
    @SerialName("counselor") COUNSELOR,
    @SerialName("staff") STAFF,
    @SerialName("admin") ADMIN
}

@Serializable
enum class ApplicationStage {
    @SerialName("draft") DRAFT,
    @SerialName("applied") APPLIED,
    @SerialName("under_review") UNDER_REVIEW,
    @SerialName("documents_pending") DOCUMENTS_PENDING,
    @SerialName("documents_verified") DOCUMENTS_VERIFIED,
    @SerialName("apostille_in_progress") APOSTILLE_IN_PROGRESS,
    @SerialName("invitation_applied") INVITATION_APPLIED,
    @SerialName("invitation_issued") INVITATION_ISSUED,
    @SerialName("visa_in_progress") VISA_IN_PROGRESS,
    @SerialName("visa_stamped") VISA_STAMPED,
    @SerialName("arrived_and_enrolled") ARRIVED_AND_ENROLLED,
    @SerialName("rejected") REJECTED,
    @SerialName("withdrawn") WITHDRAWN
}

@Serializable
enum class DocumentType {
    @SerialName("marksheet_10") MARKSHEET_10,
    @SerialName("marksheet_12") MARKSHEET_12,
    @SerialName("neet_scorecard") NEET_SCORECARD,
    @SerialName("passport_front") PASSPORT_FRONT,
    @SerialName("passport_back") PASSPORT_BACK,
    @SerialName("admission_invitation_letter") ADMISSION_INVITATION_LETTER,
    @SerialName("apostille_translation") APOSTILLE_TRANSLATION,
    @SerialName("student_visa") STUDENT_VISA,
    @SerialName("air_ticket") AIR_TICKET,
    @SerialName("medical_fitness_certificate") MEDICAL_FITNESS_CERTIFICATE,
    @SerialName("other") OTHER
}

@Serializable
enum class DocumentStatus {
    @SerialName("pending_upload") PENDING_UPLOAD,
    @SerialName("under_review") UNDER_REVIEW,
    @SerialName("verified") VERIFIED,
    @SerialName("rejected") REJECTED,
    @SerialName("expired") EXPIRED
}

@Serializable
enum class ThreadStatus {
    @SerialName("active") ACTIVE,
    @SerialName("resolved") RESOLVED,
    @SerialName("archived") ARCHIVED
}

@Serializable
data class ResponseEnvelope<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ProblemDetails? = null,
    val meta: ResponseMeta
)

@Serializable
data class ResponseMeta(
    val timestamp: String,
    @SerialName("request_id") val requestId: String? = null,
    val version: String = "0.1.0"
)

@Serializable
data class ProblemDetails(
    val type: String = "about:blank",
    val title: String,
    val status: Int,
    val detail: String,
    val code: String,
    @SerialName("invalid_params") val invalidParams: List<InvalidParam>? = null,
    @SerialName("request_id") val requestId: String? = null
)

@Serializable
data class InvalidParam(
    val name: String,
    val reason: String,
    val type: String = "value_error"
)

@Serializable
data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
    val role: UserRole? = UserRole.STUDENT
)

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String
)

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    @SerialName("expires_in_seconds") val expiresInSeconds: Int = 900,
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class PasswordResetRequest(
    val email: String
)

@Serializable
data class PasswordResetConfirm(
    val token: String,
    @SerialName("new_password") val newPassword: String
)

@Serializable
data class MessageResponse(
    val message: String
)

@Serializable
data class UserProfileResponse(
    val id: String,
    val email: String,
    val username: String,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
    val role: UserRole,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_email_verified") val isEmailVerified: Boolean = false,
    @SerialName("is_phone_verified") val isPhoneVerified: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class UserUpdateRequest(
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class UniversitySummaryResponse(
    val id: String,
    val code: String,
    val name: String,
    val city: String,
    @SerialName("ranking_russia") val rankingRussia: Int? = null,
    @SerialName("ranking_world") val rankingWorld: Int? = null,
    @SerialName("is_nmc_compliant") val isNmcCompliant: Boolean = true,
    @SerialName("has_indian_mess") val hasIndianMess: Boolean = true,
    @SerialName("hero_image_url") val heroImageUrl: String? = null,
    @SerialName("fmge_passing_rate") val fmgePassingRate: Double? = null
)

@Serializable
data class UniversityDetailResponse(
    val id: String,
    val code: String,
    val name: String,
    val city: String,
    val region: String? = null,
    @SerialName("established_year") val establishedYear: Int? = null,
    @SerialName("ranking_world") val rankingWorld: Int? = null,
    @SerialName("ranking_russia") val rankingRussia: Int? = null,
    @SerialName("course_duration_months") val courseDurationMonths: Int = 72,
    @SerialName("is_nmc_compliant") val isNmcCompliant: Boolean = true,
    @SerialName("is_who_recognized") val isWhoRecognized: Boolean = true,
    @SerialName("has_indian_mess") val hasIndianMess: Boolean = true,
    @SerialName("indian_mess_annual_fee_inr") val indianMessAnnualFeeInr: Double? = null,
    @SerialName("total_hospital_beds") val totalHospitalBeds: Int? = null,
    @SerialName("fmge_passing_rate") val fmgePassingRate: Double? = null,
    @SerialName("hero_image_url") val heroImageUrl: String? = null,
    @SerialName("gallery_image_urls") val galleryImageUrls: List<String>? = null,
    @SerialName("website_url") val websiteUrl: String? = null,
    val description: String? = null,
    @SerialName("fee_schedules") val feeSchedules: List<FeeScheduleResponse>? = null
)

@Serializable
data class FeeScheduleResponse(
    val id: String,
    @SerialName("academic_year") val academicYear: String,
    @SerialName("annual_tuition_rub") val annualTuitionRub: Double,
    @SerialName("annual_hostel_rub") val annualHostelRub: Double,
    @SerialName("mandatory_insurance_rub") val mandatoryInsuranceRub: Double? = null,
    @SerialName("one_time_registration_rub") val oneTimeRegistrationRub: Double? = null,
    @SerialName("is_active") val isActive: Boolean? = true
)

@Serializable
data class EligibilityInputDto(
    @SerialName("physics_marks") val physicsMarks: Double,
    @SerialName("chemistry_marks") val chemistryMarks: Double,
    @SerialName("biology_marks") val biologyMarks: Double,
    @SerialName("english_passed") val englishPassed: Boolean = true,
    @SerialName("student_age") val studentAge: Int,
    val category: String = "general",
    @SerialName("neet_status") val neetStatus: String,
    @SerialName("neet_score") val neetScore: Int? = null,
    @SerialName("target_university_id") val targetUniversityId: String? = null
)

@Serializable
data class EligibilityReportResponse(
    @SerialName("is_eligible") val isEligible: Boolean,
    @SerialName("is_provisional") val isProvisional: Boolean = false,
    @SerialName("pcb_percentage") val pcbPercentage: Double,
    @SerialName("pcb_cutoff_required") val pcbCutoffRequired: Double,
    @SerialName("pcb_passed") val pcbPassed: Boolean,
    @SerialName("age_passed") val agePassed: Boolean,
    @SerialName("neet_passed") val neetPassed: Boolean,
    @SerialName("english_passed") val englishPassed: Boolean,
    val summary: String,
    val warnings: List<String>? = null,
    val recommendations: List<String>? = null
)

@Serializable
data class BudgetEstimateRequest(
    @SerialName("university_id") val universityId: String,
    @SerialName("meal_plan") val mealPlan: String? = "indian_veg_nonveg",
    @SerialName("living_tier") val livingTier: String? = "standard",
    @SerialName("include_flight_budget") val includeFlightBudget: Boolean = true
)

@Serializable
data class BudgetEstimateResponse(
    @SerialName("university_id") val universityId: String,
    @SerialName("university_name") val universityName: String,
    @SerialName("hedged_forex_rate") val hedgedForexRate: Double,
    @SerialName("total_6_year_inr") val total6YearInr: Double,
    @SerialName("total_6_year_rub") val total6YearRub: Double,
    @SerialName("total_6_year_usd") val total6YearUsd: Double,
    @SerialName("savings_vs_indian_private_inr") val savingsVsIndianPrivateInr: Double,
    @SerialName("annual_breakdown") val annualBreakdown: List<AnnualCostBreakdown>
)

@Serializable
data class AnnualCostBreakdown(
    val year: Int,
    @SerialName("tuition_fee") val tuitionFee: Double,
    @SerialName("hostel_fee") val hostelFee: Double,
    @SerialName("mess_fee") val messFee: Double,
    @SerialName("insurance_and_visa") val insuranceAndVisa: Double,
    @SerialName("living_stipend") val livingStipend: Double,
    @SerialName("one_time_charges") val oneTimeCharges: Double,
    @SerialName("total_year_inr") val totalYearInr: Double,
    @SerialName("total_year_rub") val totalYearRub: Double
)

@Serializable
data class ApplicationCreateDto(
    @SerialName("university_id") val universityId: String,
    @SerialName("student_name") val studentName: String,
    val dob: String,
    val gender: String,
    val phone: String,
    val whatsapp: String? = null,
    val email: String,
    @SerialName("guardian_name") val guardianName: String,
    @SerialName("guardian_phone") val guardianPhone: String,
    @SerialName("city_state") val cityState: String,
    @SerialName("board_12th") val board12th: String,
    @SerialName("physics_marks") val physicsMarks: Double,
    @SerialName("chemistry_marks") val chemistryMarks: Double,
    @SerialName("biology_marks") val biologyMarks: Double,
    @SerialName("neet_status") val neetStatus: String,
    @SerialName("neet_score") val neetScore: Int? = null,
    @SerialName("neet_exam_year") val neetExamYear: Int? = null,
    val category: String = "general",
    @SerialName("intake_batch") val intakeBatch: String? = "September 2026",
    @SerialName("hostel_room_type") val hostelRoomType: String? = "2_sharing",
    @SerialName("indian_mess_opted") val indianMessOpted: Boolean? = true
)

@Serializable
data class ApplicationResponse(
    val id: String,
    @SerialName("dossier_number") val dossierNumber: String,
    @SerialName("user_id") val userId: String,
    @SerialName("university_id") val universityId: String,
    @SerialName("student_name") val studentName: String,
    val dob: String,
    val gender: String,
    val phone: String,
    val email: String,
    @SerialName("pcb_percentage") val pcbPercentage: Double,
    @SerialName("neet_status") val neetStatus: String,
    @SerialName("neet_score") val neetScore: Int? = null,
    val category: String,
    @SerialName("current_stage") val currentStage: ApplicationStage,
    @SerialName("current_step_number") val currentStepNumber: Int,
    @SerialName("admin_remarks") val adminRemarks: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class DocumentUploadResponse(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("application_id") val applicationId: String? = null,
    @SerialName("doc_type") val docType: DocumentType,
    @SerialName("file_name") val fileName: String,
    @SerialName("file_size_bytes") val fileSizeBytes: Int,
    @SerialName("mime_type") val mimeType: String,
    val status: DocumentStatus,
    @SerialName("is_issued_by_admin") val isIssuedByAdmin: Boolean = false,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class SignedUrlResponse(
    @SerialName("document_id") val documentId: String,
    @SerialName("signed_url") val signedUrl: String,
    @SerialName("expires_in_seconds") val expiresInSeconds: Int = 900
)

@Serializable
data class CreateThreadDto(
    val subject: String? = null
)

@Serializable
data class ChatThreadResponse(
    val id: String,
    @SerialName("student_id") val studentId: String,
    @SerialName("assigned_staff_id") val assignedStaffId: String? = null,
    val status: ThreadStatus,
    val subject: String,
    @SerialName("last_message_at") val lastMessageAt: String,
    val messages: List<ChatMessageResponse>? = null
)

@Serializable
data class ChatMessageCreateDto(
    @SerialName("message_text") val messageText: String,
    val attachments: List<String>? = null,
    @SerialName("client_message_id") val clientMessageId: String? = null
)

@Serializable
data class ChatMessageResponse(
    val id: String,
    @SerialName("thread_id") val threadId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("sender_role") val senderRole: UserRole,
    @SerialName("message_text") val messageText: String,
    val attachments: List<String>? = null,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("read_at") val readAt: String? = null,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class InquiryCreateDto(
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("target_university_id") val targetUniversityId: String? = null,
    val message: String,
    @SerialName("budget_range") val budgetRange: String? = null
)

@Serializable
data class InquiryResponse(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val email: String,
    val phone: String,
    @SerialName("target_university_id") val targetUniversityId: String? = null,
    val message: String,
    @SerialName("budget_range") val budgetRange: String? = null,
    val status: String,
    val replies: List<InquiryReplyResponse>? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class InquiryReplyResponse(
    val id: String,
    @SerialName("inquiry_id") val inquiryId: String,
    @SerialName("counselor_user_id") val counselorUserId: String,
    @SerialName("reply_text") val replyText: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class CallBookingCreateDto(
    @SerialName("student_name") val studentName: String,
    @SerialName("student_phone") val studentPhone: String,
    @SerialName("preferred_slot") val preferredSlot: String
)

@Serializable
data class CallBookingResponse(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("student_name") val studentName: String,
    @SerialName("student_phone") val studentPhone: String,
    @SerialName("preferred_slot") val preferredSlot: String,
    val status: String,
    @SerialName("counselor_notes") val counselorNotes: String? = null,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class PlatformFeedbackCreateDto(
    @SerialName("feedback_type") val feedbackType: String,
    val rating: Int? = null,
    val message: String,
    @SerialName("device_info") val deviceInfo: String? = null
)

@Serializable
data class PlatformFeedbackResponse(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val rating: Int? = null,
    @SerialName("feedback_type") val feedbackType: String,
    val message: String,
    @SerialName("device_info") val deviceInfo: String? = null,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class AICounselorRequest(
    val prompt: String,
    @SerialName("chat_history") val chatHistory: List<Map<String, String>>? = null,
    @SerialName("target_university_id") val targetUniversityId: String? = null
)

@Serializable
data class AICounselorResponse(
    val response: String,
    val model: String? = null,
    @SerialName("grounded_context_applied") val groundedContextApplied: Boolean? = true,
    val sources: List<String>? = null
)

@Serializable
data class PaginatedData<T>(
    val items: List<T>,
    @SerialName("total_count") val totalCount: Int,
    val page: Int,
    @SerialName("page_size") val pageSize: Int,
    @SerialName("total_pages") val totalPages: Int
)

@Serializable
data class AdminStatsResponse(
    @SerialName("total_applications") val totalApplications: Int,
    @SerialName("pending_documents_count") val pendingDocumentsCount: Int,
    @SerialName("active_chat_threads_count") val activeChatThreadsCount: Int,
    @SerialName("open_inquiries_count") val openInquiriesCount: Int
)

@Serializable
data class StageTransitionDto(
    @SerialName("target_stage") val targetStage: String,
    val remarks: String? = null,
    val metadata: Map<String, String>? = null
)

@Serializable
data class VerifyDocumentDto(
    val status: String, // "verified" | "rejected"
    val remarks: String? = null
)
