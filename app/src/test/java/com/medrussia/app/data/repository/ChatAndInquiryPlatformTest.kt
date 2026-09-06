package com.medrussia.app.data.repository

import com.medrussia.app.data.remote.platform.model.CallBookingCreateDto
import com.medrussia.app.data.remote.platform.model.CallBookingResponse
import com.medrussia.app.data.remote.platform.model.ChatMessageCreateDto
import com.medrussia.app.data.remote.platform.model.ChatMessageResponse
import com.medrussia.app.data.remote.platform.model.ChatThreadResponse
import com.medrussia.app.data.remote.platform.model.InquiryCreateDto
import com.medrussia.app.data.remote.platform.model.InquiryResponse
import com.medrussia.app.data.remote.platform.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatAndInquiryPlatformTest {

    @Test
    fun testChatMessageResponseToDtoMapping() {
        val message = ChatMessageResponse(
            id = "msg_12345",
            threadId = "th_789",
            senderId = "usr_student_01",
            senderRole = UserRole.STUDENT,
            messageText = "Hello, what are the hostel fees for Sechenov?",
            attachments = null,
            isRead = false,
            createdAt = "2026-09-01T12:00:00Z"
        )

        val dto = message.toChatMessageDto("usr_student_01")

        assertEquals("msg_12345", dto.id)
        assertEquals("usr_student_01", dto.senderId)
        assertEquals("You", dto.senderName)
        assertEquals("Hello, what are the hostel fees for Sechenov?", dto.messageText)
    }

    @Test
    fun testCounselorMessageToDtoMapping() {
        val message = ChatMessageResponse(
            id = "msg_counselor_999",
            threadId = "th_789",
            senderId = "usr_staff_01",
            senderRole = UserRole.COUNSELOR,
            messageText = "Hostel fees are 110,000 RUB annually.",
            attachments = null,
            isRead = true,
            createdAt = "2026-09-01T12:05:00Z"
        )

        val dto = message.toChatMessageDto("usr_student_01")

        assertEquals("msg_counselor_999", dto.id)
        assertEquals("usr_staff_01", dto.senderId)
        assertEquals("Counselor", dto.senderName)
        assertEquals("Hostel fees are 110,000 RUB annually.", dto.messageText)
        assertTrue(dto.isRead)
    }

    @Test
    fun testInquiryCreateDtoStructure() {
        val dto = InquiryCreateDto(
            name = "Rohan Verma",
            email = "rohan@example.com",
            phone = "+919876543210",
            message = "Interested in Kazan Federal University September 2026 batch.",
            targetUniversityId = "uni_kaz_01"
        )

        assertEquals("Rohan Verma", dto.name)
        assertEquals("uni_kaz_01", dto.targetUniversityId)
    }

    @Test
    fun testCallBookingCreateDtoStructure() {
        val booking = CallBookingCreateDto(
            studentName = "Pooja Patel",
            studentPhone = "+919876543211",
            preferredSlot = "2026-09-05 14:00 - 15:00"
        )

        assertEquals("Pooja Patel", booking.studentName)
        assertEquals("+919876543211", booking.studentPhone)
        assertEquals("2026-09-05 14:00 - 15:00", booking.preferredSlot)
    }
}
