package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.AdminStatsResponse
import com.medrussia.app.data.remote.platform.model.StageTransitionDto
import com.medrussia.app.data.remote.platform.model.VerifyDocumentDto
import org.junit.Assert.assertEquals
import org.junit.Test

class AdminPlatformTest {

    @Test
    fun testAdminStatsResponseStructure() {
        val stats = AdminStatsResponse(
            totalApplications = 142,
            pendingDocumentsCount = 18,
            activeChatThreadsCount = 35,
            openInquiriesCount = 22
        )

        assertEquals(142, stats.totalApplications)
        assertEquals(18, stats.pendingDocumentsCount)
        assertEquals(35, stats.activeChatThreadsCount)
        assertEquals(22, stats.openInquiriesCount)
    }

    @Test
    fun testStageTransitionDtoStructure() {
        val dto = StageTransitionDto(
            targetStage = "mvd_invitation_applied",
            remarks = "Provisional admission letter issued by Sechenov.",
            metadata = mapOf("invitation_reference" to "MVD-2026-999")
        )

        assertEquals("mvd_invitation_applied", dto.targetStage)
        assertEquals("Provisional admission letter issued by Sechenov.", dto.remarks)
        assertEquals("MVD-2026-999", dto.metadata?.get("invitation_reference"))
    }

    @Test
    fun testVerifyDocumentDtoStructure() {
        val dto = VerifyDocumentDto(
            status = "verified",
            remarks = "Official passport bio page verified."
        )

        assertEquals("verified", dto.status)
        assertEquals("Official passport bio page verified.", dto.remarks)
    }
}
