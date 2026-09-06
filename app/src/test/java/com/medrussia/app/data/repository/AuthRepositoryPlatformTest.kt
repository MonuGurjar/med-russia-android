package com.medrussia.app.data.repository

import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.data.remote.platform.TokenManager
import com.medrussia.app.data.remote.platform.model.UserProfileResponse
import com.medrussia.app.data.remote.platform.model.UserRole
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryPlatformTest {

    @Test
    fun testUserProfileResponseMapping() {
        val platformUser = UserProfileResponse(
            id = "usr-12345",
            email = "rahul@example.com",
            username = "rahul_s",
            fullName = "Rahul Sharma",
            phone = "+919876543210",
            role = UserRole.STUDENT,
            isEmailVerified = true,
            createdAt = "2026-09-01T12:00:00Z"
        )

        val userDto = platformUser.toUserProfileDto()

        assertEquals("usr-12345", userDto.id)
        assertEquals("rahul@example.com", userDto.email)
        assertEquals("Rahul Sharma", userDto.name)
        assertEquals("Rahul Sharma", userDto.fullName)
        assertEquals("+919876543210", userDto.phone)
        assertEquals("RS", userDto.initials)
    }

    @Test
    fun testInitialSessionStatusFlow() = runTest {
        val tokenManager = TokenManager(null)
        tokenManager.clearTokens()
        val authRepo = AuthRepository(tokenManager = tokenManager)

        assertEquals(false, tokenManager.isAuthenticated.value)
    }
}
