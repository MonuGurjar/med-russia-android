package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.CallBookingCreateDto
import com.medrussia.app.data.remote.platform.model.CallBookingResponse
import com.medrussia.app.data.remote.platform.model.InquiryCreateDto
import com.medrussia.app.data.remote.platform.model.InquiryResponse
import com.medrussia.app.data.remote.platform.model.PlatformFeedbackCreateDto
import com.medrussia.app.data.remote.platform.model.PlatformFeedbackResponse
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer

/**
 * Dedicated Repository for Inquiries, Phone Bookings & Feedback on MedRussia Platform.
 */
class PlatformInquiryRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun submitInquiry(dto: InquiryCreateDto): Result<InquiryResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/inquiries",
                body = dto,
                requestSerializer = InquiryCreateDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(InquiryResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyInquiries(): Result<List<InquiryResponse>> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/inquiries/me",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    ListSerializer(InquiryResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun bookCall(dto: CallBookingCreateDto): Result<CallBookingResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/inquiries/bookings",
                body = dto,
                requestSerializer = CallBookingCreateDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(CallBookingResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitPlatformFeedback(dto: PlatformFeedbackCreateDto): Result<PlatformFeedbackResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/inquiries/feedback",
                body = dto,
                requestSerializer = PlatformFeedbackCreateDto.serializer(),
                responseSerializer = ResponseEnvelope.serializer(PlatformFeedbackResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
