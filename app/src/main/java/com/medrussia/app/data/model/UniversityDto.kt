package com.medrussia.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UniversityDto(
    val id: String,
    val code: String? = null,
    val name: String,
    val city: String,
    @SerialName("annual_tuition_rub") val annualTuitionRub: Long = 0,
    @SerialName("annual_hostel_rub") val annualHostelRub: Long = 0,
    val ranking: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("is_nmc_recognized") val isNmcRecognized: Boolean = true,
    @SerialName("has_indian_mess") val hasIndianMess: Boolean = true,
    @SerialName("established_year") val establishedYear: Int? = null,
    @SerialName("course_duration_years") val courseDurationYears: Double = 6.0,
    val description: String? = null,
    @SerialName("website_url") val websiteUrl: String? = null
)
