package com.medrussia.app.data.remote.platform

import com.medrussia.app.data.remote.platform.model.ProblemDetails

/**
 * Standardized RFC 7807 Exception hierarchy for the MedRussia Platform API.
 */
sealed class PlatformApiException(
    val statusCode: Int,
    val problem: ProblemDetails?,
    override val message: String
) : Exception(message) {

    class BadRequestException(problem: ProblemDetails?) :
        PlatformApiException(400, problem, problem?.detail ?: "Invalid request parameters.")

    class UnauthorizedException(problem: ProblemDetails?) :
        PlatformApiException(401, problem, problem?.detail ?: "Authentication required or credentials invalid.")

    class ForbiddenException(problem: ProblemDetails?) :
        PlatformApiException(403, problem, problem?.detail ?: "Access denied to this platform resource.")

    class NotFoundException(problem: ProblemDetails?) :
        PlatformApiException(404, problem, problem?.detail ?: "Requested platform resource was not found.")

    class ConflictException(problem: ProblemDetails?) :
        PlatformApiException(409, problem, problem?.detail ?: "Resource state conflict.")

    class ValidationException(problem: ProblemDetails?) :
        PlatformApiException(422, problem, problem?.detail ?: "Schema validation failed.")

    class RateLimitException(problem: ProblemDetails?) :
        PlatformApiException(429, problem, problem?.detail ?: "Too many requests. Please slow down.")

    class ServerException(statusCode: Int, problem: ProblemDetails?) :
        PlatformApiException(statusCode, problem, problem?.detail ?: "Internal platform error occurred.")

    class NetworkException(override val message: String, override val cause: Throwable? = null) :
        PlatformApiException(0, null, message)

    class SerializationException(override val message: String, override val cause: Throwable? = null) :
        PlatformApiException(0, null, message)

    companion object {
        fun fromStatusCode(statusCode: Int, problem: ProblemDetails?): PlatformApiException {
            return when (statusCode) {
                400 -> BadRequestException(problem)
                401 -> UnauthorizedException(problem)
                403 -> ForbiddenException(problem)
                404 -> NotFoundException(problem)
                409 -> ConflictException(problem)
                422 -> ValidationException(problem)
                429 -> RateLimitException(problem)
                in 500..599 -> ServerException(statusCode, problem)
                else -> ServerException(statusCode, problem)
            }
        }
    }
}
