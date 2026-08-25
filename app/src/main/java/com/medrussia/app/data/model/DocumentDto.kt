package com.medrussia.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DocumentDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("doc_type") val docType: String, // "passport", "marksheet_10", "marksheet_12", "neet_scorecard", "medical_fitness", "passport_photo", "admission_letter", "invitation_letter", "visa", "flight_ticket"
    @SerialName("file_name") val fileName: String,
    @SerialName("file_url") val fileUrl: String,
    @SerialName("file_size") val fileSize: String? = null,
    val status: String = "uploaded", // "uploaded", "under_review", "verified", "rejected", "available", "processing"
    @SerialName("is_issued_by_admin") val isIssuedByAdmin: Boolean = false,
    @SerialName("ref_number") val refNumber: String? = null,
    @SerialName("issuing_authority") val issuingAuthority: String? = null,
    @SerialName("reviewer_remarks") val reviewerRemarks: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
