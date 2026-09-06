package com.medrussia.app.data.remote.platform

import com.medrussia.app.data.remote.platform.model.ApplicationResponse
import com.medrussia.app.data.remote.platform.model.ApplicationStage
import com.medrussia.app.data.remote.platform.model.BudgetEstimateResponse
import com.medrussia.app.data.remote.platform.model.ChatThreadResponse
import com.medrussia.app.data.remote.platform.model.EligibilityReportResponse
import com.medrussia.app.data.remote.platform.model.ProblemDetails
import com.medrussia.app.data.remote.platform.model.ResponseEnvelope
import com.medrussia.app.data.remote.platform.model.ThreadStatus
import com.medrussia.app.data.remote.platform.model.TokenResponse
import com.medrussia.app.data.remote.platform.model.UniversitySummaryResponse
import com.medrussia.app.data.remote.platform.model.UserRole
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformApiSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    @Test
    fun testTokenResponseDeserialization() {
        val payload = """
            {
                "success": true,
                "data": {
                    "access_token": "mock_jwt_access_token",
                    "token_type": "bearer",
                    "expires_in_seconds": 900,
                    "refresh_token": "mock_refresh_token"
                },
                "meta": {
                    "timestamp": "2026-09-01T12:00:00Z",
                    "request_id": "req-12345",
                    "version": "0.1.0"
                }
            }
        """.trimIndent()

        val envelope = json.decodeFromString(
            ResponseEnvelope.serializer(TokenResponse.serializer()),
            payload
        )

        assertTrue(envelope.success)
        assertNotNull(envelope.data)
        assertEquals("mock_jwt_access_token", envelope.data?.accessToken)
        assertEquals("mock_refresh_token", envelope.data?.refreshToken)
        assertEquals(900, envelope.data?.expiresInSeconds)
    }

    @Test
    fun testEligibilityReportDeserialization() {
        val payload = """
            {
                "success": true,
                "data": {
                    "is_eligible": true,
                    "is_provisional": false,
                    "pcb_percentage": 68.5,
                    "pcb_cutoff_required": 50.0,
                    "pcb_passed": true,
                    "age_passed": true,
                    "neet_passed": true,
                    "english_passed": true,
                    "summary": "Candidate is fully compliant with NMC FMGL 2021 regulations."
                },
                "meta": {
                    "timestamp": "2026-09-01T12:00:00Z",
                    "request_id": "req-999",
                    "version": "0.1.0"
                }
            }
        """.trimIndent()

        val envelope = json.decodeFromString(
            ResponseEnvelope.serializer(EligibilityReportResponse.serializer()),
            payload
        )

        assertTrue(envelope.success)
        val data = envelope.data!!
        assertTrue(data.isEligible)
        assertEquals(68.5, data.pcbPercentage, 0.01)
        assertEquals(50.0, data.pcbCutoffRequired, 0.01)
    }

    @Test
    fun testApplicationResponseDeserialization() {
        val payload = """
            {
                "success": true,
                "data": {
                    "id": "app-uuid-123",
                    "dossier_number": "MR-2026-00042",
                    "user_id": "user-uuid-123",
                    "university_id": "uni-uuid-123",
                    "student_name": "Rahul Sharma",
                    "dob": "2006-05-15",
                    "gender": "male",
                    "phone": "+919876543210",
                    "email": "rahul@example.com",
                    "pcb_percentage": 72.0,
                    "neet_status": "qualified",
                    "category": "general",
                    "current_stage": "applied",
                    "current_step_number": 1
                },
                "meta": {
                    "timestamp": "2026-09-01T12:00:00Z",
                    "request_id": "req-app-1",
                    "version": "0.1.0"
                }
            }
        """.trimIndent()

        val envelope = json.decodeFromString(
            ResponseEnvelope.serializer(ApplicationResponse.serializer()),
            payload
        )

        val app = envelope.data!!
        assertEquals("MR-2026-00042", app.dossierNumber)
        assertEquals(ApplicationStage.APPLIED, app.currentStage)
        assertEquals(1, app.currentStepNumber)
    }

    @Test
    fun testRFC7807ProblemDetailsDeserialization() {
        val payload = """
            {
                "type": "https://api.medrussia.com/errors/validation-error",
                "title": "Validation Error",
                "status": 422,
                "detail": "Invalid candidate data provided.",
                "code": "VALIDATION_FAILED",
                "invalid_params": [
                    {
                        "name": "physics_marks",
                        "reason": "Marks cannot exceed 100",
                        "type": "value_error"
                    }
                ],
                "request_id": "req-err-422"
            }
        """.trimIndent()

        val problem = json.decodeFromString<ProblemDetails>(payload)
        assertEquals(422, problem.status)
        assertEquals("VALIDATION_FAILED", problem.code)
        assertEquals(1, problem.invalidParams?.size)
        assertEquals("physics_marks", problem.invalidParams?.first()?.name)
    }
}
