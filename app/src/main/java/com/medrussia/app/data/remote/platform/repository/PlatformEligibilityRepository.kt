package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.EligibilityInputDto
import com.medrussia.app.data.remote.platform.model.EligibilityReportResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod

/**
 * Dedicated Repository for Statutory NMC Eligibility Checks on MedRussia Platform.
 */
class PlatformEligibilityRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun evaluateEligibility(input: EligibilityInputDto): Result<EligibilityReportResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/eligibility/evaluate",
                body = input,
                requestSerializer = EligibilityInputDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(EligibilityReportResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
