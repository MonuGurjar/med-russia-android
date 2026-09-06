package com.medrussia.app.data.remote.platform

import com.medrussia.app.BuildConfig
import com.medrussia.app.data.remote.platform.model.ProblemDetails
import com.medrussia.app.data.remote.platform.model.RefreshTokenRequest
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.TokenResponse
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.util.UUID

/**
 * Robust, unified HTTP Client for MedRussia FastAPI Platform.
 * Supports automatic 15-minute token refresh, RFC 7807 problem details parsing,
 * request correlation IDs, and multipart uploads.
 */
class PlatformApiClient(
    val baseUrl: String = BuildConfig.PLATFORM_API_URL.ifBlank { "https://medrussia-platform.onrender.com" },
    val tokenManager: TokenManager = TokenManager.getInstance(),
    private val httpClient: HttpClient = HttpClient(OkHttp)
) {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val refreshMutex = Mutex()

    fun buildUrl(path: String): String {
        val cleanBase = baseUrl.trim().trimEnd('/')
        val normalizedBase = if (cleanBase.endsWith("/api/v1")) {
            cleanBase.removeSuffix("/api/v1")
        } else {
            cleanBase
        }
        val cleanPath = "/" + path.trim().trimStart('/')
        return "$normalizedBase$cleanPath"
    }

    /**
     * Executes an authenticated or public HTTP request to the platform.
     */
    suspend fun <Req, Res> execute(
        method: HttpMethod,
        path: String,
        body: Req? = null,
        requestSerializer: KSerializer<Req>? = null,
        responseSerializer: KSerializer<ResponseEnvelope<Res>>,
        requiresAuth: Boolean = true
    ): Res = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(path)
        val requestId = UUID.randomUUID().toString()

        try {
            var token = if (requiresAuth) tokenManager.getAccessToken() else null

            var response = sendRequest(method, fullUrl, body, requestSerializer, token, requestId)

            // Handle 401 with Token Refresh
            if (response.status.value == 401 && requiresAuth) {
                val refreshed = refreshAccessToken()
                if (refreshed) {
                    token = tokenManager.getAccessToken()
                    response = sendRequest(method, fullUrl, body, requestSerializer, token, requestId)
                }
            }

            val responseBody = response.bodyAsText()

            if (response.status.isSuccess()) {
                val envelope = json.decodeFromString(responseSerializer, responseBody)
                envelope.data ?: throw PlatformApiException.ServerException(
                    response.status.value,
                    envelope.error
                )
            } else {
                val problem = try {
                    val envelope = json.decodeFromString(responseSerializer, responseBody)
                    envelope.error
                } catch (_: Exception) {
                    try {
                        json.decodeFromString<ProblemDetails>(responseBody)
                    } catch (_: Exception) {
                        null
                    }
                }
                throw PlatformApiException.fromStatusCode(response.status.value, problem)
            }
        } catch (e: PlatformApiException) {
            throw e
        } catch (e: kotlinx.serialization.SerializationException) {
            throw PlatformApiException.SerializationException("Platform payload deserialization error: ${e.message}", e)
        } catch (e: IllegalArgumentException) {
            throw PlatformApiException.SerializationException("Platform payload parsing error: ${e.message}", e)
        } catch (e: Exception) {
            throw PlatformApiException.NetworkException("Platform network error: ${e.message}", e)
        }
    }

    /**
     * Executes an authenticated or unauthenticated HTTP request against the MedRussia Platform,
     * returning nullable data when the response payload data field is null.
     */
    suspend fun <Req, Res> executeNullable(
        method: HttpMethod,
        path: String,
        body: Req?,
        requestSerializer: KSerializer<Req>?,
        responseSerializer: KSerializer<ResponseEnvelope<Res>>,
        requiresAuth: Boolean = true
    ): Res? = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(path)
        val requestId = UUID.randomUUID().toString()

        try {
            var token = if (requiresAuth) tokenManager.getAccessToken() else null

            var response = sendRequest(method, fullUrl, body, requestSerializer, token, requestId)

            // Handle 401 with Token Refresh
            if (response.status.value == 401 && requiresAuth) {
                val refreshed = refreshAccessToken()
                if (refreshed) {
                    token = tokenManager.getAccessToken()
                    response = sendRequest(method, fullUrl, body, requestSerializer, token, requestId)
                }
            }

            val responseBody = response.bodyAsText()

            if (response.status.isSuccess()) {
                val envelope = json.decodeFromString(responseSerializer, responseBody)
                envelope.data
            } else {
                val problem = try {
                    val envelope = json.decodeFromString(responseSerializer, responseBody)
                    envelope.error
                } catch (_: Exception) {
                    try {
                        json.decodeFromString<ProblemDetails>(responseBody)
                    } catch (_: Exception) {
                        null
                    }
                }
                throw PlatformApiException.fromStatusCode(response.status.value, problem)
            }
        } catch (e: PlatformApiException) {
            throw e
        } catch (e: kotlinx.serialization.SerializationException) {
            throw PlatformApiException.SerializationException("Platform payload deserialization error: ${e.message}", e)
        } catch (e: IllegalArgumentException) {
            throw PlatformApiException.SerializationException("Platform payload parsing error: ${e.message}", e)
        } catch (e: Exception) {
            throw PlatformApiException.NetworkException("Platform network error: ${e.message}", e)
        }
    }

    /**
     * Uploads a file multipart payload to the platform.
     */
    suspend fun <Res> uploadFile(
        path: String,
        docType: String,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String,
        applicationId: String? = null,
        responseSerializer: KSerializer<ResponseEnvelope<Res>>
    ): Res = withContext(Dispatchers.IO) {
        val fullUrl = buildUrl(path)
        val requestId = UUID.randomUUID().toString()
        var token = tokenManager.getAccessToken()

        try {
            val multipartContent = MultiPartFormDataContent(
                formData {
                    append("doc_type", docType)
                    if (applicationId != null) {
                        append("application_id", applicationId)
                    }
                    append(
                        key = "file",
                        value = fileBytes,
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, mimeType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        }
                    )
                }
            )

            var response = httpClient.request(fullUrl) {
                this.method = HttpMethod.Post
                header("X-Request-ID", requestId)
                if (token != null) {
                    header("Authorization", "Bearer $token")
                }
                setBody(multipartContent)
            }

            if (response.status.value == 401) {
                val refreshed = refreshAccessToken()
                if (refreshed) {
                    token = tokenManager.getAccessToken()
                    response = httpClient.request(fullUrl) {
                        this.method = HttpMethod.Post
                        header("X-Request-ID", requestId)
                        if (token != null) {
                            header("Authorization", "Bearer $token")
                        }
                        setBody(multipartContent)
                    }
                }
            }

            val responseBody = response.bodyAsText()
            if (response.status.isSuccess()) {
                val envelope = json.decodeFromString(responseSerializer, responseBody)
                envelope.data ?: throw PlatformApiException.ServerException(
                    response.status.value,
                    envelope.error
                )
            } else {
                val problem = try {
                    val envelope = json.decodeFromString(responseSerializer, responseBody)
                    envelope.error
                } catch (_: Exception) {
                    try {
                        json.decodeFromString<ProblemDetails>(responseBody)
                    } catch (_: Exception) {
                        null
                    }
                }
                throw PlatformApiException.fromStatusCode(response.status.value, problem)
            }
        } catch (e: PlatformApiException) {
            throw e
        } catch (e: Exception) {
            throw PlatformApiException.NetworkException("Platform upload error: ${e.message}", e)
        }
    }

    private suspend fun <Req> sendRequest(
        method: HttpMethod,
        url: String,
        body: Req?,
        requestSerializer: KSerializer<Req>?,
        token: String?,
        requestId: String
    ): HttpResponse {
        return httpClient.request(url) {
            this.method = method
            header("X-Request-ID", requestId)
            header("Accept", "application/json")

            if (token != null) {
                header("Authorization", "Bearer $token")
            }

            if (body != null && requestSerializer != null) {
                contentType(ContentType.Application.Json)
                val jsonString = json.encodeToString(requestSerializer, body)
                setBody(jsonString)
            }
        }
    }

    private suspend fun refreshAccessToken(): Boolean = refreshMutex.withLock {
        val refreshToken = tokenManager.getRefreshToken() ?: return false

        return try {
            val response = httpClient.request(buildUrl("/api/v1/auth/refresh-token")) {
                this.method = HttpMethod.Post
                contentType(ContentType.Application.Json)
                val body = json.encodeToString(
                    RefreshTokenRequest.serializer(),
                    RefreshTokenRequest(refreshToken = refreshToken)
                )
                setBody(body)
            }

            if (response.status.isSuccess()) {
                val responseBody = response.bodyAsText()
                val envelope = json.decodeFromString(
                    ResponseEnvelope.serializer(TokenResponse.serializer()),
                    responseBody
                )
                val tokenResponse = envelope.data
                if (tokenResponse != null) {
                    tokenManager.saveTokens(tokenResponse)
                    true
                } else {
                    tokenManager.clearTokens()
                    false
                }
            } else {
                tokenManager.clearTokens()
                false
            }
        } catch (_: Exception) {
            tokenManager.clearTokens()
            false
        }
    }

    companion object {
        @Volatile
        private var defaultClient: PlatformApiClient? = null

        fun getDefault(baseUrl: String? = null): PlatformApiClient {
            return defaultClient ?: synchronized(this) {
                defaultClient ?: PlatformApiClient(
                    baseUrl = baseUrl ?: BuildConfig.PLATFORM_API_URL.ifBlank { "https://medrussia-platform.onrender.com" }
                ).also { defaultClient = it }
            }
        }
    }
}
