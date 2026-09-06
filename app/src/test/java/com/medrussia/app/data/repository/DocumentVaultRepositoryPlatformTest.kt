package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.DocumentStatus
import com.medrussia.app.data.remote.platform.model.DocumentType
import com.medrussia.app.data.remote.platform.model.DocumentUploadResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentVaultRepositoryPlatformTest {

    @Test
    fun testDocumentUploadResponseToDtoMapping() {
        val response = DocumentUploadResponse(
            id = "doc_test_123",
            userId = "usr_456",
            applicationId = "app_789",
            docType = DocumentType.PASSPORT_FRONT,
            fileName = "passport_front.pdf",
            fileSizeBytes = 204800,
            mimeType = "application/pdf",
            status = DocumentStatus.VERIFIED,
            isIssuedByAdmin = false,
            createdAt = "2026-09-01T12:00:00Z"
        )

        val dto = response.toDocumentDto()

        assertEquals("doc_test_123", dto.id)
        assertEquals("usr_456", dto.userId)
        assertEquals("passport_front", dto.docType)
        assertEquals("passport_front.pdf", dto.fileName)
        assertEquals("verified", dto.status)
        assertEquals("200 KB", dto.fileSize)
    }

    @Test
    fun testAdminIssuedDocumentMapping() {
        val issuedResponse = DocumentUploadResponse(
            id = "doc_invitation_999",
            userId = "usr_456",
            applicationId = "app_789",
            docType = DocumentType.ADMISSION_INVITATION_LETTER,
            fileName = "official_invitation.pdf",
            fileSizeBytes = 512000,
            mimeType = "application/pdf",
            status = DocumentStatus.VERIFIED,
            isIssuedByAdmin = true,
            createdAt = "2026-09-01T12:30:00Z"
        )

        val dto = issuedResponse.toDocumentDto()

        assertEquals("admission_invitation_letter", dto.docType)
        assertTrue(dto.isIssuedByAdmin)
        assertEquals("verified", dto.status)
    }
}
