package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.BudgetEstimateRequest
import com.medrussia.app.data.remote.platform.model.BudgetEstimateResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod

/**
 * Dedicated Repository for Multi-Currency 6-Year Budget Calculations on MedRussia Platform.
 */
class PlatformCalculatorRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun estimateBudget(request: BudgetEstimateRequest): Result<BudgetEstimateResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/calculator/estimate",
                body = request,
                requestSerializer = BudgetEstimateRequest.serializer(),
                responseSerializer = ResponseEnvelope.serializer(BudgetEstimateResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
