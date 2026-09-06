package com.medrussia.app.data.remote.platform

import com.medrussia.app.data.remote.platform.model.InvalidParam
import com.medrussia.app.data.remote.platform.model.ProblemDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformApiErrorTest {

    @Test
    fun testFromStatusCodeMapping() {
        val problem400 = ProblemDetails(title = "Bad Request", status = 400, detail = "Bad syntax", code = "BAD_REQUEST")
        val ex400 = PlatformApiException.fromStatusCode(400, problem400)
        assertTrue(ex400 is PlatformApiException.BadRequestException)
        assertEquals(400, ex400.statusCode)
        assertEquals("Bad syntax", ex400.message)

        val problem401 = ProblemDetails(title = "Unauthorized", status = 401, detail = "Token expired", code = "UNAUTHORIZED")
        val ex401 = PlatformApiException.fromStatusCode(401, problem401)
        assertTrue(ex401 is PlatformApiException.UnauthorizedException)
        assertEquals(401, ex401.statusCode)

        val problem403 = ProblemDetails(title = "Forbidden", status = 403, detail = "Admin only", code = "FORBIDDEN")
        val ex403 = PlatformApiException.fromStatusCode(403, problem403)
        assertTrue(ex403 is PlatformApiException.ForbiddenException)

        val problem404 = ProblemDetails(title = "Not Found", status = 404, detail = "Resource missing", code = "NOT_FOUND")
        val ex404 = PlatformApiException.fromStatusCode(404, problem404)
        assertTrue(ex404 is PlatformApiException.NotFoundException)

        val problem409 = ProblemDetails(title = "Conflict", status = 409, detail = "Duplicate email", code = "CONFLICT")
        val ex409 = PlatformApiException.fromStatusCode(409, problem409)
        assertTrue(ex409 is PlatformApiException.ConflictException)

        val problem422 = ProblemDetails(
            title = "Unprocessable Content",
            status = 422,
            detail = "Validation failed",
            code = "VALIDATION_ERROR",
            invalidParams = listOf(InvalidParam(name = "email", reason = "Invalid email format"))
        )
        val ex422 = PlatformApiException.fromStatusCode(422, problem422)
        assertTrue(ex422 is PlatformApiException.ValidationException)
        assertEquals(1, ex422.problem?.invalidParams?.size)

        val problem429 = ProblemDetails(title = "Rate Limit", status = 429, detail = "Too many requests", code = "RATE_LIMIT")
        val ex429 = PlatformApiException.fromStatusCode(429, problem429)
        assertTrue(ex429 is PlatformApiException.RateLimitException)

        val problem500 = ProblemDetails(title = "Internal Error", status = 500, detail = "DB crash", code = "INTERNAL_SERVER_ERROR")
        val ex500 = PlatformApiException.fromStatusCode(500, problem500)
        assertTrue(ex500 is PlatformApiException.ServerException)
        assertEquals(500, ex500.statusCode)
    }

    @Test
    fun testNetworkException() {
        val netEx = PlatformApiException.NetworkException("Connection timed out")
        assertEquals(0, netEx.statusCode)
        assertEquals("Connection timed out", netEx.message)
    }
}
