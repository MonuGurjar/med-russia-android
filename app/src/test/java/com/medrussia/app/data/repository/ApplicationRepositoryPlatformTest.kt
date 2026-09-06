package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.ApplicationResponse
import com.medrussia.app.data.remote.platform.model.ApplicationStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApplicationRepositoryPlatformTest {

    @Test
    fun testApplicationResponseToDtoMapping() {
        val appResponse = ApplicationResponse(
            id = "app_12345",
            dossierNumber = "RU-2026-0001",
            userId = "usr_999",
            universityId = "uni_sec_01",
            studentName = "Rahul Sharma",
            dob = "2007-08-15",
            gender = "male",
            phone = "+919876543210",
            email = "rahul@example.com",
            pcbPercentage = 68.5,
            neetStatus = "qualified",
            neetScore = 420,
            category = "general",
            currentStage = ApplicationStage.INVITATION_ISSUED,
            currentStepNumber = 3,
            adminRemarks = "Ministry Invitation Letter issued.",
            createdAt = "2026-09-01T12:00:00Z"
        )

        val dto = appResponse.toApplicationDto()

        assertEquals("RU-2026-0001", dto.id)
        assertEquals("usr_999", dto.studentId)
        assertEquals("Rahul Sharma", dto.studentName)
        assertEquals("Ministry Invitation Letter Issued", dto.status)
        assertEquals(3, dto.currentStep)
        assertEquals("Ministry Invitation Letter issued.", dto.remarks)
    }

    @Test
    fun testMilestoneStagesMapping() {
        val appliedApp = ApplicationResponse(
            id = "app_applied",
            dossierNumber = "RU-2026-0002",
            userId = "usr_100",
            universityId = "uni_kaz_01",
            studentName = "Pooja Patel",
            dob = "2007-05-10",
            gender = "female",
            phone = "+919876543211",
            email = "pooja@example.com",
            pcbPercentage = 72.0,
            neetStatus = "qualified",
            category = "general",
            currentStage = ApplicationStage.APPLIED,
            currentStepNumber = 1
        )

        val dto = appliedApp.toApplicationDto()
        assertEquals(1, dto.currentStep)
        assertEquals("Submitted & Under Review", dto.status)
    }
}
