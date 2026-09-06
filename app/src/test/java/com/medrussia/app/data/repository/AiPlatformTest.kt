package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.AICounselorRequest
import com.medrussia.app.data.remote.platform.model.AICounselorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiPlatformTest {

    @Test
    fun testAICounselorRequestDtoStructure() {
        val request = AICounselorRequest(
            prompt = "What is the NMC 54-month requirement?",
            chatHistory = listOf(mapOf("role" to "user", "content" to "Hello")),
            targetUniversityId = "uni_kaz_01"
        )

        assertEquals("What is the NMC 54-month requirement?", request.prompt)
        assertEquals("uni_kaz_01", request.targetUniversityId)
        assertEquals(1, request.chatHistory?.size)
    }

    @Test
    fun testAICounselorResponseDtoStructure() {
        val response = AICounselorResponse(
            response = "Under statutory NMC FMGL 2021 regulations, MBBS in Russia is 54 months plus 12 months internship.",
            model = "gemini-1.5-pro",
            groundedContextApplied = true,
            sources = listOf("NMC FMGL 2021 Gazette")
        )

        assertEquals("gemini-1.5-pro", response.model)
        assertTrue(response.groundedContextApplied == true)
        assertEquals(1, response.sources?.size)
        assertTrue(response.response.contains("54 months"))
    }
}
