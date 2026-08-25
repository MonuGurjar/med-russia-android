package com.medrussia.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    val name: String,
    val phone: String? = null,
    @SerialName("neet_score") val neetScore: Int? = null,
    val budget: String? = null,
    @SerialName("shortlisted_universities") val shortlistedUniversities: List<String> = emptyList(),
    val documents: JsonObject? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val fullName: String get() = name
    val displayName: String get() = name.ifBlank { email.substringBefore("@") }
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercase() }
            .joinToString("")
            .ifBlank { "MD" }
}
