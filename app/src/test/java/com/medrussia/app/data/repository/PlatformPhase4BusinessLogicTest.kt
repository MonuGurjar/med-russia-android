package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PlatformPhase4BusinessLogicTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun testBudgetEstimateResponseSerialization() {
        val jsonPayload = """
            {
                "university_id": "550e8400-e29b-41d4-a716-446655440000",
                "university_name": "Bashkir State Medical University",
                "currency_base": "RUB",
                "hedged_forex_rate": 0.95,
                "total_6_year_rub": 3150000.0,
                "total_6_year_inr": 2992500.0,
                "total_6_year_usd": 35000.0,
                "savings_vs_indian_private_inr": 5507500.0,
                "annual_breakdown": [
                    {
                        "year": 1,
                        "tuition_fee": 340000.0,
                        "hostel_fee": 40000.0,
                        "mess_fee": 90000.0,
                        "insurance_and_visa": 35000.0,
                        "living_stipend": 144000.0,
                        "one_time_charges": 150000.0,
                        "total_year_inr": 799000.0,
                        "total_year_rub": 841052.0
                    }
                ]
            }
        """.trimIndent()

        val response = json.decodeFromString<BudgetEstimateResponse>(jsonPayload)

        assertEquals("550e8400-e29b-41d4-a716-446655440000", response.universityId)
        assertEquals("Bashkir State Medical University", response.universityName)
        assertEquals(0.95, response.hedgedForexRate, 0.001)
        assertEquals(2992500.0, response.total6YearInr, 0.1)
        assertEquals(5507500.0, response.savingsVsIndianPrivateInr, 0.1)
        assertEquals(1, response.annualBreakdown.size)
        assertEquals(1, response.annualBreakdown[0].year)
        assertEquals(799000.0, response.annualBreakdown[0].totalYearInr, 0.1)
    }

    @Test
    fun testEligibilityEvaluationSerialization() {
        val jsonPayload = """
            {
                "is_eligible": true,
                "is_provisional": false,
                "pcb_percentage": 65.67,
                "pcb_cutoff_required": 50.0,
                "pcb_passed": true,
                "age_passed": true,
                "neet_passed": true,
                "english_passed": true,
                "summary": "Candidate is fully eligible for NMC FMGL 2021 admissions.",
                "warnings": [],
                "recommendations": [
                    "Eligible for 100% English medium Russian medical universities",
                    "Proceed to seat reservation"
                ]
            }
        """.trimIndent()

        val response = json.decodeFromString<EligibilityReportResponse>(jsonPayload)

        assertTrue(response.isEligible)
        assertFalse(response.isProvisional)
        assertEquals(65.67, response.pcbPercentage, 0.01)
        assertEquals(50.0, response.pcbCutoffRequired, 0.01)
        assertTrue(response.pcbPassed)
        assertTrue(response.agePassed)
        assertTrue(response.neetPassed)
        assertTrue(response.englishPassed)
        assertEquals(2, response.recommendations?.size)
    }

    @Test
    fun testAICounselorRequestAndResponseSerialization() {
        val req = AICounselorRequest(
            prompt = "What is the tuition fee and NMC status for Kazan Federal University?",
            chatHistory = listOf(
                mapOf("role" to "user", "content" to "Hello"),
                mapOf("role" to "assistant", "content" to "Hello! How can I assist you with MBBS in Russia today?")
            ),
            targetUniversityId = "550e8400-e29b-41d4-a716-446655440001"
        )

        val encoded = json.encodeToString(AICounselorRequest.serializer(), req)
        assertTrue(encoded.contains("What is the tuition fee"))
        assertTrue(encoded.contains("target_university_id"))

        val jsonResponse = """
            {
                "response": "Kazan Federal University is fully NMC compliant with a tuition fee of ~4,60,000 RUB/year.",
                "model": "gemini-2.5-flash",
                "grounded_context_applied": true,
                "sources": ["universities_catalog", "nmc_gazette_2021"]
            }
        """.trimIndent()

        val decoded = json.decodeFromString<AICounselorResponse>(jsonResponse)
        assertTrue(decoded.response.contains("Kazan Federal University"))
        assertEquals("gemini-2.5-flash", decoded.model)
        assertEquals(true, decoded.groundedContextApplied)
        assertEquals(2, decoded.sources?.size)
    }

    @Test
    fun testChatThreadAndMessageSerialization() {
        val jsonMessage = """
            {
                "id": "msg_c01",
                "thread_id": "thread_t01",
                "sender_id": "user_u01",
                "sender_role": "student",
                "message_text": "When will my admission invitation letter arrive?",
                "is_read": false,
                "created_at": "2026-09-03T23:00:00Z"
            }
        """.trimIndent()

        val message = json.decodeFromString<ChatMessageResponse>(jsonMessage)
        assertEquals("msg_c01", message.id)
        assertEquals("thread_t01", message.threadId)
        assertEquals(UserRole.STUDENT, message.senderRole)
        assertEquals("When will my admission invitation letter arrive?", message.messageText)
        assertFalse(message.isRead)
    }
}
