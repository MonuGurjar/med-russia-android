package com.medrussia.app.data.remote.platform.repository

import com.medrussia.app.data.remote.platform.PlatformApiClient
import com.medrussia.app.data.remote.platform.model.MessageResponse
import com.medrussia.app.data.remote.platform.model.PaginatedData
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.UniversityDetailResponse
import com.medrussia.app.data.remote.platform.model.UniversitySummaryResponse
import io.ktor.http.HttpMethod
import kotlinx.serialization.builtins.ListSerializer

/**
 * Dedicated Repository for University Catalog & Shortlists on MedRussia Platform.
 */
class PlatformUniversityRepository(
    private val client: PlatformApiClient = PlatformApiClient.getDefault()
) {
    suspend fun getUniversities(
        page: Int = 1,
        pageSize: Int = 50,
        query: String? = null,
        city: String? = null
    ): Result<PaginatedData<UniversitySummaryResponse>> {
        return try {
            val queryParams = buildList {
                add("page=$page")
                add("page_size=$pageSize")
                if (!query.isNullOrBlank()) add("query=$query")
                if (!city.isNullOrBlank()) add("city=$city")
            }.joinToString("&")

            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/universities?$queryParams",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    PaginatedData.serializer(UniversitySummaryResponse.serializer())
                ),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUniversityById(id: String): Result<UniversityDetailResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/universities/$id",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(UniversityDetailResponse.serializer()),
                requiresAuth = false
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getShortlistedUniversities(): Result<List<UniversitySummaryResponse>> {
        return try {
            val response = client.execute(
                method = HttpMethod.Get,
                path = "/api/v1/users/me/shortlists",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(
                    ListSerializer(UniversitySummaryResponse.serializer())
                ),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addShortlist(universityId: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Post,
                path = "/api/v1/users/me/shortlists/$universityId",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeShortlist(universityId: String): Result<MessageResponse> {
        return try {
            val response = client.execute(
                method = HttpMethod.Delete,
                path = "/api/v1/users/me/shortlists/$universityId",
                body = null as String?,
                requestSerializer = null,
                responseSerializer = ResponseEnvelope.serializer(MessageResponse.serializer()),
                requiresAuth = true
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
