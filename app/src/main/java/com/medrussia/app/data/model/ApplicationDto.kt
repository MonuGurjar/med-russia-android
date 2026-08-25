package com.medrussia.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApplicationDto(
    val id: String,
    @SerialName("student_id") val studentId: String,
    @SerialName("student_name") val studentName: String = "",
    val dob: String = "",
    val gender: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val email: String = "",
    @SerialName("guardian_name") val guardianName: String = "",
    @SerialName("guardian_phone") val guardianPhone: String = "",
    @SerialName("city_state") val cityState: String = "",
    @SerialName("board_12th") val board12th: String = "",
    @SerialName("pcb_percentage") val pcbPercentage: String = "",
    @SerialName("neet_status") val neetStatus: String = "",
    @SerialName("neet_score") val neetScore: String = "",
    val category: String = "",
    @SerialName("selected_university_id") val selectedUniversityId: String = "bashkir",
    @SerialName("intake_batch") val intakeBatch: String = "September 2026 Batch",
    @SerialName("hostel_sharing") val hostelSharing: String = "2-Sharing (Standard)",
    @SerialName("indian_mess") val indianMess: Boolean = true,
    val status: String = "submitted", // "submitted", "under_review", "invitation_issued", "visa_apostille", "campus_arrival"
    @SerialName("current_step") val currentStep: Int = 1, // 1 to 5
    @SerialName("total_steps") val totalSteps: Int = 5,
    @SerialName("step_title") val stepTitle: String? = "Application Submitted",
    val remarks: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
